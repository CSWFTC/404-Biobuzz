package org.firstinspires.ftc.teamcode

import com.bylazar.configurables.annotations.Configurable
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.firstinspires.ftc.teamcode.helpers.Drivetrain
import org.firstinspires.ftc.teamcode.helpers.GamepadButton
import org.firstinspires.ftc.teamcode.helpers.Intake
import org.firstinspires.ftc.teamcode.helpers.Outtake
import org.firstinspires.ftc.teamcode.helpers.Transfer
import kotlin.math.abs
import kotlin.math.max


@TeleOp(name = "Driver Control")
@Configurable
class DriverControl : LinearOpMode() {
    companion object {
        @JvmField
        var invertX = true

        @JvmField
        var invertY = true

        @JvmField
        var invertSpin = true
    }

    override fun runOpMode() {
        val dt = Drivetrain(hardwareMap)
        val intake = Intake(hardwareMap)
        val outtake = Outtake(hardwareMap)
        val transfer = Transfer(hardwareMap)

        val intakeButton = GamepadButton { gamepad2.a }
        val fireButton = GamepadButton { gamepad2.y }
        val transferButton = GamepadButton { gamepad2.left_bumper }
        val invertIntakeButton = GamepadButton { gamepad2.b }

        waitForStart()
        runBlocking {
            val childJobs = launch {
                launch { outtake.loop() }
                launch { intakeButton.loop() }
                launch { fireButton.loop() }
                launch { invertIntakeButton.loop() }
            }
            yield()
            while (opModeIsActive()) {
                val x = gamepad1.left_stick_x * (if (invertX) 1 else -1)
                val y = -gamepad1.left_stick_y * (if (invertY) 1 else -1)
                val spin = gamepad1.right_stick_x * (if (invertSpin) 1 else -1)
                val denominator = max(1f, abs(x) + abs(y) + abs(spin)).toDouble()
                dt.fr.power = (x + y - spin) / denominator
                dt.rl.power = (x + y + spin) / denominator
                dt.rr.power = (y - x - spin) / denominator
                dt.fl.power = (y - x + spin) / denominator
                if (intakeButton.justPressed)
                    intake.toggle()
                if (fireButton.justPressed)
                    outtake.toggle()
                if (invertIntakeButton.justPressed)
                    intake.invert()
                if (transferButton.justPressed)
                    transfer.toggle()
                yield()
            }
            childJobs.cancel()
        }
    }
}