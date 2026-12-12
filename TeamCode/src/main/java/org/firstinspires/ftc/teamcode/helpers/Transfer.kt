package org.firstinspires.ftc.teamcode.helpers

import com.bylazar.configurables.annotations.Configurable
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap

@Configurable
class Transfer(hardwareMap: HardwareMap) {
    companion object {
        @JvmField
        var power = 1.0

        @JvmField
        var direction = DcMotorSimple.Direction.REVERSE
    }

    private val motor = hardwareMap.get("transferMotor") as DcMotor
    var on = false
        set(value) {
            motor.power = if (value) {
                power
            } else {
                0.0
            }
            field = value
        }

    init {
        motor.direction = direction
    }
    fun invert(){
        motor.direction = if(motor.direction == DcMotorSimple.Direction.REVERSE){
            DcMotorSimple.Direction.FORWARD
        } else {
            DcMotorSimple.Direction.REVERSE
        }
    }
    fun toggle() {
        on = !on
    }
}