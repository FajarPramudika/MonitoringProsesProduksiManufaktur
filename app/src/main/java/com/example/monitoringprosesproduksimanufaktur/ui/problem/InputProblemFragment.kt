package com.example.monitoringprosesproduksimanufaktur.ui.problem

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.databinding.FragmentInputProblemBinding
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ProblemViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class InputProblemFragment : Fragment() {

    private var _binding: FragmentInputProblemBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProblemViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private var prefillLineId: Int = 0
    private var prefillMachineId: Int = 0
    private var linesList: List<Line> = emptyList()

    private var currentPhotoUri: Uri? = null
    private var selectedPhotoFile: File? = null

    // Camera launcher
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            displayAndCompressPhoto(currentPhotoUri!!)
        }
    }

    // Gallery launcher
    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            displayAndCompressPhoto(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            prefillLineId = it.getInt("prefillLineId", 0)
            prefillMachineId = it.getInt("prefillMachineId", 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputProblemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
    }

    private fun setupViews() {
        // Categories & Impacts per PRD §8.6
        val categories = arrayOf("Sensor", "Mechanical", "Electrical", "Quality", "Other")
        binding.spinnerProbCategory.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, categories
        )

        val impacts = arrayOf("Stop Produksi", "Reduced Speed", "Minor")
        binding.spinnerProbImpact.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, impacts
        )

        // Photo Buttons
        binding.btnTakePhotoCamera.setOnClickListener {
            takePhotoFromCamera()
        }

        binding.btnPickPhotoGallery.setOnClickListener {
            pickGalleryLauncher.launch("image/*")
        }

        binding.btnRemovePhoto.setOnClickListener {
            selectedPhotoFile = null
            binding.cardPhotoPreview.visibility = View.GONE
        }

        // Submit Button
        binding.btnSubmitProblem.setOnClickListener {
            submitProblem()
        }
    }

    private fun takePhotoFromCamera() {
        try {
            val photoFile = File.createTempFile("camera_temp_", ".jpg", requireContext().cacheDir)
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                photoFile
            )
            currentPhotoUri = uri
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal membuka kamera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayAndCompressPhoto(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (bitmap != null) {
                    val compressedFile = File.createTempFile("problem_compressed_", ".jpg", requireContext().cacheDir)
                    val outStream = FileOutputStream(compressedFile)
                    // Compress to max 85% JPEG to keep payload light
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outStream)
                    outStream.flush()
                    outStream.close()

                    selectedPhotoFile = compressedFile

                    withContext(Dispatchers.Main) {
                        binding.cardPhotoPreview.visibility = View.VISIBLE
                        binding.ivPhotoPreview.setImageBitmap(bitmap)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Gagal memproses gambar: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.lines.collect { lines ->
                        linesList = lines
                        val lineNames = if (lines.isNotEmpty()) {
                            lines.map { it.lineName }
                        } else {
                            (1..10).map { "Line ${String.format(Locale.US, "%02d", it)}" }
                        }
                        binding.spinnerProbLine.adapter = ArrayAdapter(
                            requireContext(), android.R.layout.simple_spinner_dropdown_item, lineNames
                        )

                        // Cascading machine list on line selection
                        binding.spinnerProbLine.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                                updateMachineSpinner(position + 1)
                            }
                            override fun onNothingSelected(parent: AdapterView<*>?) {}
                        }

                        // Apply prefill if available
                        if (prefillLineId > 0 && prefillLineId <= lineNames.size) {
                            binding.spinnerProbLine.setSelection(prefillLineId - 1)
                            updateMachineSpinner(prefillLineId)
                        } else {
                            updateMachineSpinner(1)
                        }
                    }
                }

                launch {
                    viewModel.submitState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.btnSubmitProblem.isEnabled = false
                                binding.btnSubmitProblem.text = "Mengirim Laporan..."
                            }
                            is Resource.Success -> {
                                binding.btnSubmitProblem.isEnabled = true
                                binding.btnSubmitProblem.text = "Kirim Laporan Problem"
                                Toast.makeText(requireContext(), "Laporan problem berhasil dikirim!", Toast.LENGTH_SHORT).show()
                                viewModel.resetSubmitState()
                                findNavController().navigate(R.id.navigation_dashboard)
                            }
                            is Resource.Error -> {
                                binding.btnSubmitProblem.isEnabled = true
                                binding.btnSubmitProblem.text = "Kirim Laporan Problem"
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                                viewModel.resetSubmitState()
                            }
                            null -> {}
                        }
                    }
                }
            }
        }
    }

    private fun updateMachineSpinner(lineNum: Int) {
        val lineCode = String.format(Locale.US, "L%02d", lineNum)
        val machines = (1..10).map { "Machine ${String.format(Locale.US, "%02d", it)} ($lineCode-M${String.format(Locale.US, "%02d", it)})" }
        binding.spinnerProbMachine.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, machines
        )

        // Apply prefill machine
        if (prefillMachineId > 0) {
            val machineIndex = (prefillMachineId - 1) % 10
            if (machineIndex in machines.indices) {
                binding.spinnerProbMachine.setSelection(machineIndex)
            }
            prefillMachineId = 0 // Reset after first application
        }
    }

    private fun submitProblem() {
        val linePos = binding.spinnerProbLine.selectedItemPosition
        val lineId = if (linesList.isNotEmpty() && linePos < linesList.size) linesList[linePos].id else linePos + 1

        val machinePos = binding.spinnerProbMachine.selectedItemPosition
        val machineId = (lineId - 1) * 10 + (machinePos + 1)

        val category = binding.spinnerProbCategory.selectedItem.toString()
        val impact = binding.spinnerProbImpact.selectedItem.toString()
        val description = binding.etProbDescription.text.toString().trim()
        val reporter = binding.etProbReportedBy.text.toString().trim()

        if (description.length < 10) {
            Toast.makeText(requireContext(), "Deskripsi kerusakan minimal 10 karakter", Toast.LENGTH_SHORT).show()
            return
        }

        if (reporter.isEmpty()) {
            Toast.makeText(requireContext(), "Nama pelapor wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        var photoPart: MultipartBody.Part? = null
        if (selectedPhotoFile != null && selectedPhotoFile!!.exists()) {
            val reqBody = selectedPhotoFile!!.asRequestBody("image/jpeg".toMediaTypeOrNull())
            photoPart = MultipartBody.Part.createFormData("photo", selectedPhotoFile!!.name, reqBody)
        }

        viewModel.submitProblem(
            lineId = lineId,
            machineId = machineId,
            category = category,
            description = description,
            impact = impact,
            reportedBy = reporter,
            photoPart = photoPart
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
