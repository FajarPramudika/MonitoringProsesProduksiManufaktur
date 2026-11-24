package com.example.monitoringprosesproduksimanufaktur.ui.production

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.databinding.FragmentInputProductionBinding
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ProductionViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class InputProductionFragment : Fragment() {

    private var _binding: FragmentInputProductionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductionViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private var linesList: List<Line> = emptyList()
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputProductionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
    }

    private fun setupViews() {
        // Date & Time Defaults
        binding.btnPickProdDate.text = dateFormat.format(calendar.time)
        binding.btnPickProdTime.text = timeFormat.format(calendar.time)

        binding.btnPickProdDate.setOnClickListener {
            val datePicker = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    binding.btnPickProdDate.text = dateFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            // Disallow future dates
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }

        binding.btnPickProdTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    binding.btnPickProdTime.text = timeFormat.format(calendar.time)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        // Shift spinner
        val shifts = arrayOf("Shift 1 (Pagi)", "Shift 2 (Siang)", "Shift 3 (Malam)")
        binding.spinnerProdShift.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, shifts
        )

        // Machine spinner setup with "All Line" option
        val machines = mutableListOf("All Line (Semua Mesin)")
        for (i in 1..10) {
            machines.add("Machine ${String.format(Locale.US, "%02d", i)}")
        }
        binding.spinnerProdMachine.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, machines
        )

        // Live calculations listener
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                calculateLiveOutputs()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        binding.etProdOk.addTextChangedListener(textWatcher)
        binding.etProdReject.addTextChangedListener(textWatcher)

        // Calculate initial values
        calculateLiveOutputs()

        // Submit Button
        binding.btnSubmitProduction.setOnClickListener {
            submitForm()
        }
    }

    private fun calculateLiveOutputs() {
        val okStr = binding.etProdOk.text.toString().trim()
        val rejectStr = binding.etProdReject.text.toString().trim()

        val ok = okStr.toIntOrNull() ?: 0
        val reject = rejectStr.toIntOrNull() ?: 0
        val total = ok + reject

        val rejectRate = if (total > 0) (reject.toDouble() / total) * 100 else 0.0
        val achievement = (ok.toDouble() / 1000.0) * 100 // Target per line 1.000

        binding.tvCalcTotalOutput.text = "$total pcs"
        binding.tvCalcRejectRate.text = String.format(Locale.US, "%.2f%%", rejectRate)
        binding.tvCalcAchievement.text = String.format(Locale.US, "%.1f%%", achievement)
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
                        binding.spinnerProdLine.adapter = ArrayAdapter(
                            requireContext(), android.R.layout.simple_spinner_dropdown_item, lineNames
                        )
                    }
                }

                launch {
                    viewModel.submitState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.btnSubmitProduction.isEnabled = false
                                binding.btnSubmitProduction.text = "Menyimpan..."
                            }
                            is Resource.Success -> {
                                binding.btnSubmitProduction.isEnabled = true
                                binding.btnSubmitProduction.text = "Simpan Hasil Produksi"
                                Toast.makeText(requireContext(), "Data produksi berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                viewModel.resetSubmitState()
                                findNavController().navigate(R.id.navigation_monitoring)
                            }
                            is Resource.Error -> {
                                binding.btnSubmitProduction.isEnabled = true
                                binding.btnSubmitProduction.text = "Simpan Hasil Produksi"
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

    private fun submitForm() {
        val selectedLinePos = binding.spinnerProdLine.selectedItemPosition
        val lineId = if (linesList.isNotEmpty() && selectedLinePos < linesList.size) {
            linesList[selectedLinePos].id
        } else {
            selectedLinePos + 1
        }

        val selectedMachinePos = binding.spinnerProdMachine.selectedItemPosition
        val machineId = if (selectedMachinePos == 0) null else selectedMachinePos

        val date = binding.btnPickProdDate.text.toString()
        val time = binding.btnPickProdTime.text.toString()
        val shift = binding.spinnerProdShift.selectedItemPosition + 1

        val ok = binding.etProdOk.text.toString().trim().toIntOrNull()
        val reject = binding.etProdReject.text.toString().trim().toIntOrNull()
        val operator = binding.etProdOperator.text.toString().trim()
        val notes = binding.etProdNotes.text.toString().trim()

        if (ok == null || ok < 0 || reject == null || reject < 0) {
            Toast.makeText(requireContext(), "Produksi OK dan Reject harus berupa angka >= 0", Toast.LENGTH_SHORT).show()
            return
        }

        if (operator.isEmpty()) {
            Toast.makeText(requireContext(), "Nama operator wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.submitProduction(
            lineId = lineId,
            machineId = machineId,
            productionDate = date,
            shift = shift,
            productionTime = time,
            productionOk = ok,
            rejectQty = reject,
            operatorName = operator,
            notes = notes.ifEmpty { null }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
