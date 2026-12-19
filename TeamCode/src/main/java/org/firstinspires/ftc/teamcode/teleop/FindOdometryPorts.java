package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Find Odometry Ports", group = "Test")
public class FindOdometryPorts extends LinearOpMode {
    @Override
    public void runOpMode() {
        DcMotorEx fl = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        DcMotorEx fr = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        DcMotorEx bl = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        DcMotorEx br = hardwareMap.get(DcMotorEx.class, "back_right_drive");

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addData("front_left_drive", fl.getCurrentPosition());
            telemetry.addData("front_right_drive", fr.getCurrentPosition());
            telemetry.addData("back_left_drive", bl.getCurrentPosition());
            telemetry.addData("back_right_drive", br.getCurrentPosition());
            telemetry.update();
        }
    }
}
