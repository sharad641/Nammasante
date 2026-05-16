package com.jenugumpu.ui.grading

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import com.jenugumpu.HoneyGrader
import com.jenugumpu.databinding.FragmentGradingBinding

class GradingFragment : Fragment() {

    private var _binding: FragmentGradingBinding? = null
    private val binding get() = _binding!!

    private var selectedColor = HoneyGrader.Color.LIGHT_GOLDEN
    private var moistureValue = 18f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGradingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ── Moisture Seek Bar (simulated refractometer) ───────────────────────
        binding.seekBarMoisture.apply {
            min = 14
            max = 30
            progress = 18
        }

        binding.seekBarMoisture.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                moistureValue = progress.toFloat()
                binding.tvMoistureValue.text = "$progress%"
                updateGradeResult()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        // ── Color selector buttons ─────────────────────────────────────────────
        binding.btnColorLight.setOnClickListener {
            selectedColor = HoneyGrader.Color.LIGHT_GOLDEN
            updateColorSelection()
            updateGradeResult()
        }
        binding.btnColorAmber.setOnClickListener {
            selectedColor = HoneyGrader.Color.AMBER
            updateColorSelection()
            updateGradeResult()
        }
        binding.btnColorDark.setOnClickListener {
            selectedColor = HoneyGrader.Color.DARK
            updateColorSelection()
            updateGradeResult()
        }

        // ── Floral source chips (display only) ────────────────────────────────
        // Chips are set in XML with static text

        updateColorSelection()
        updateGradeResult()
    }

    private fun updateColorSelection() {
        val alpha = 0.35f
        binding.btnColorLight.alpha = if (selectedColor == HoneyGrader.Color.LIGHT_GOLDEN) 1f else alpha
        binding.btnColorAmber.alpha = if (selectedColor == HoneyGrader.Color.AMBER) 1f else alpha
        binding.btnColorDark.alpha  = if (selectedColor == HoneyGrader.Color.DARK) 1f else alpha
    }

    private fun updateGradeResult() {
        val grade = HoneyGrader.grade(selectedColor, moistureValue)
        binding.tvGradeResult.text    = HoneyGrader.gradeLabelFull(grade)
        binding.tvGradeDesc.text      = HoneyGrader.gradeDescription(grade)
        binding.tvGradePrice.text     = "₹${HoneyGrader.retailPricePerKg(grade)}/kg"
        binding.tvMoistureValue.text  = "${moistureValue.toInt()}%"

        val tip = when {
            moistureValue < 18f -> "✓ Excellent — Grade A eligible"
            moistureValue <= 21f -> "⚠ Acceptable — Grade B range"
            else -> "✗ High moisture — risk of fermentation"
        }
        binding.tvMoistureTip.text = tip
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}