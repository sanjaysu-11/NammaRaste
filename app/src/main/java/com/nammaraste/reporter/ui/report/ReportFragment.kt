package com.nammaraste.reporter.ui.report

import android.content.ContentValues
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.nammaraste.reporter.R
import com.nammaraste.reporter.data.model.IssueType
import com.nammaraste.reporter.data.model.Severity
import com.nammaraste.reporter.databinding.FragmentReportBinding
import com.nammaraste.reporter.utils.PermissionHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * ReportFragment — the core screen where users capture a photo and submit reports.
 * Uses CameraX for smooth, non-lagging preview on mid-range devices.
 * Report is saved in under 3 clicks: Capture → Select Type → Submit.
 */
class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReportViewModel by viewModels()

    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private var cameraProvider: ProcessCameraProvider? = null

    // Permission launcher for Camera + Location
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startCamera()
            viewModel.fetchLocation()
        } else {
            Toast.makeText(context, "Camera and location permissions are required", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()

        checkPermissionsAndStart()
        observeViewModel()
        setupIssueTypeSelection()
        setupSeveritySelection()
        setupClickListeners()
    }

    private fun checkPermissionsAndStart() {
        if (PermissionHelper.hasAllPermissions(requireContext())) {
            startCamera()
            viewModel.fetchLocation()
        } else {
            permissionLauncher.launch(PermissionHelper.getMissingPermissions(requireContext()))
        }
    }

    /**
     * Initializes CameraX with Preview + ImageCapture use cases.
     * Uses back camera by default.
     */
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
            }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    viewLifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
                binding.layoutCameraPlaceholder.visibility = View.GONE
                binding.cameraPreview.visibility = View.VISIBLE
                binding.btnCapture.isEnabled = true
            } catch (e: Exception) {
                Toast.makeText(context, "Camera initialization failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    /**
     * Captures a photo using CameraX ImageCapture.
     * Saves to app-specific storage and updates ViewModel.
     */
    private fun capturePhoto() {
        val imageCapture = imageCapture ?: return

        // Create output file in app's private storage
        val photoFile = File(
            requireContext().filesDir,
            "NR_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        binding.btnCapture.isClickable = false
        binding.btnCapture.alpha = 0.6f
        binding.btnCapture.text = "⏳Capturing..."

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    viewModel.capturedPhotoPath = photoFile.absolutePath
                    binding.tvPhotoStatus.text = "Photo captured ✓"
                    binding.tvPhotoStatus.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.green_success)
                    )
                    binding.btnCapture.isClickable = true
                    binding.btnCapture.alpha = 1f
                    binding.btnCapture.text = "📷  Capture Photo"
                    binding.btnSubmit.isEnabled = true
                }

                override fun onError(exception: ImageCaptureException) {
                    binding.btnCapture.isClickable = true
                    binding.btnCapture.alpha = 1f
                    binding.btnCapture.text = "📷  Capture Photo"
                    Toast.makeText(context, "Capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun setupIssueTypeSelection() {
        val typeButtons = mapOf(
            binding.btnTypePothole to IssueType.POTHOLE,
            binding.btnTypeBrokenLight to IssueType.BROKEN_LIGHT,
            binding.btnTypeBlockedDrain to IssueType.BLOCKED_DRAIN,
            binding.btnTypeDamagedSign to IssueType.DAMAGED_SIGN
        )

        typeButtons.forEach { (button, issueType) ->
            button.setOnClickListener {
                viewModel.selectedIssueType = issueType

                typeButtons.keys.forEach { btn ->
                    btn.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), android.R.color.transparent)
                    )
                    btn.strokeColor = ContextCompat.getColorStateList(requireContext(), R.color.gray_muted)

                    btn.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.slate_dark)
                    )
                }

                // Highlight selected
                button.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.orange_primary)
                )
                button.setTextColor(
                    ContextCompat.getColor(requireContext(), android.R.color.white)
                )
            }
        }

        // Default selection
        binding.btnTypePothole.performClick()
    }

    private fun setupSeveritySelection() {
        val severityButtons = mapOf(
            binding.btnSevLow to Severity.LOW,
            binding.btnSevMedium to Severity.MEDIUM,
            binding.btnSevHigh to Severity.HIGH
        )

        severityButtons.forEach { (button, severity) ->
            button.setOnClickListener {
                viewModel.selectedSeverity = severity

                severityButtons.keys.forEach { btn ->
                    btn.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), android.R.color.transparent)
                    )
                    btn.strokeColor = ContextCompat.getColorStateList(requireContext(), R.color.gray_muted)

                    btn.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.slate_dark)
                    )
                }

                // Highlight selected
                button.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.orange_primary)
                )
                button.setTextColor(
                    ContextCompat.getColor(requireContext(), android.R.color.white)
                )
            }
        }

        // Default selection
        binding.btnSevMedium.performClick()
    }

    private fun setupClickListeners() {
        binding.btnCapture.setOnClickListener { capturePhoto() }

        binding.btnSubmit.setOnClickListener {
            viewModel.submitReport()
        }

        binding.btnNewReport.setOnClickListener {

            // Reset ViewModel
            viewModel.resetState()

            // Switch screens
            binding.layoutSuccess.visibility = View.GONE
            binding.layoutForm.visibility = View.VISIBLE

            // Reset photo
            viewModel.capturedPhotoPath = ""
            binding.tvPhotoStatus.text = "No photo yet"
            binding.tvPhotoStatus.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.gray_muted)
            )

            // Reset capture button
            binding.btnCapture.isClickable = true
            binding.btnCapture.alpha = 1f
            binding.btnCapture.text = "📷  Capture Photo"

            // Reset submit button
            binding.btnSubmit.isEnabled = false

            // 🔥 Reset Issue Type UI
            val typeButtons = listOf(
                binding.btnTypePothole,
                binding.btnTypeBrokenLight,
                binding.btnTypeBlockedDrain,
                binding.btnTypeDamagedSign
            )

            typeButtons.forEach { btn ->
                btn.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), android.R.color.transparent)
                )
                btn.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.slate_dark)
                )
            }

            binding.btnTypePothole.performClick()

            // 🔥 Reset Severity UI
            val severityButtons = listOf(
                binding.btnSevLow,
                binding.btnSevMedium,
                binding.btnSevHigh
            )

            severityButtons.forEach { btn ->
                btn.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), android.R.color.transparent)
                )
                btn.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.slate_dark)
                )
            }

            binding.btnSevMedium.performClick()
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ReportUiState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmit.isEnabled = false
                }
                is ReportUiState.FetchingLocation -> {
                    binding.tvLocation.text = "Fetching GPS location..."
                }
                is ReportUiState.LocationReady -> {
                    binding.tvLocation.text = state.address
                }
                is ReportUiState.LocationError -> {
                    binding.tvLocation.text = "Location unavailable — tap to retry"
                    binding.tvLocation.setOnClickListener { viewModel.fetchLocation() }
                }
                is ReportUiState.Submitting -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSubmit.isEnabled = false
                    binding.btnSubmit.text = "Submitting..."
                }
                is ReportUiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutForm.visibility = View.GONE
                    binding.layoutSuccess.visibility = View.VISIBLE
                    binding.tvTicketId.text = state.ticketId
                    binding.btnSubmit.text = "Submit Report"
                    Toast.makeText(context, "Report submitted: ${state.ticketId}", Toast.LENGTH_LONG).show()
                }
                is ReportUiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Submit Report"
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.locationResult.observe(viewLifecycleOwner) { location ->
            location?.let {
                binding.tvLocation.text = it.address
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        _binding = null
    }
}
