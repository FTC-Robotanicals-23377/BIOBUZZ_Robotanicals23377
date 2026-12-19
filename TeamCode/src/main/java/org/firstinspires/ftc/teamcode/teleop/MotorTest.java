package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Test: Drive Motors")
public class MotorTest extends OpMode {
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;

    @Override
    public void init() {
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        backLeftDrive = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        backRightDrive = hardwareMap.get(DcMotorEx.class, "back_right_drive");

        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);
    }

    @Override
    public void loop() {
        // Hold one button: that wheel (and only that wheel) should spin forward
        frontLeftDrive.setPower(gamepad1.x ? 0.35 : 0);
        frontRightDrive.setPower(gamepad1.y ? 0.35 : 0);
        backLeftDrive.setPower(gamepad1.a ? 0.35 : 0);
        backRightDrive.setPower(gamepad1.b ? 0.35 : 0);

        telemetry.addLine("X = front left, Y = front right");
        telemetry.addLine("A = back left, B = back right");
    }
}