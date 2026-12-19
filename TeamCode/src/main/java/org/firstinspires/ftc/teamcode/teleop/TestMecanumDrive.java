package org.firstinspires.ftc.teamcode.teleop;


import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp
public class TestMecanumDrive extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        // Declare our motors

        DcMotor frontLeftMotor = hardwareMap.dcMotor.get("front_left_drive");
        DcMotor backLeftMotor = hardwareMap.dcMotor.get("back_left_drive");
        DcMotor frontRightMotor = hardwareMap.dcMotor.get("front_right_drive");
        DcMotor backRightMotor = hardwareMap.dcMotor.get("back_right_drive");


        frontRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            double speed = 0.35;
            if (gamepad1.left_stick_y<-0.2) {
                frontLeftMotor.setPower(speed);
                backLeftMotor.setPower((speed+0.05));
                frontRightMotor.setPower(speed);
                backRightMotor.setPower(speed);
            }else if(gamepad1.left_stick_y>0.2) {
                frontLeftMotor.setPower(-speed);
                backLeftMotor.setPower(-(speed+0.05));
                frontRightMotor.setPower(-speed);
                backRightMotor.setPower(-speed);
            } else if(gamepad1.left_stick_x>0.2) { // right motors spin the opposite way that is expected
                frontLeftMotor.setPower(speed);
                backLeftMotor.setPower(speed+0.02);
                frontRightMotor.setPower(-(speed+0.01));
                backRightMotor.setPower(speed);
            } else if(gamepad1.left_stick_x<-0.2) {
                frontLeftMotor.setPower(speed+0.05);
                backLeftMotor.setPower(-(speed+0.01));
                frontRightMotor.setPower(speed);
                backRightMotor.setPower(-(speed));
            }else{
                frontLeftMotor.setPower(0);
                backLeftMotor.setPower(0);
                frontRightMotor.setPower(0);
                backRightMotor.setPower(0);
            }
            if(gamepad1.right_stick_x>0.2){
                frontLeftMotor.setPower(speed);
                backLeftMotor.setPower(-(speed));
                frontRightMotor.setPower(-(speed));
                backRightMotor.setPower(-speed);
            } else if(gamepad1.right_stick_x<-0.2){
                frontLeftMotor.setPower(-(speed));
                backLeftMotor.setPower(-speed);
                frontRightMotor.setPower(speed);
                backRightMotor.setPower(speed);
            } else{
                frontLeftMotor.setPower(0);
                backLeftMotor.setPower(0);
                frontRightMotor.setPower(0);
                backRightMotor.setPower(0);
            }








//            double y = -gamepad1.left_stick_y * speed;
//            double x = gamepad1.left_stick_x * speed;
//            double rx = gamepad1.right_stick_x * speed;
//
//
//            double frontLeftPower = y + x + rx;
//            double backLeftPower = y - x + rx;
//            double frontRightPower = y - x - rx;
//            double backRightPower = y + x - rx;
//
//// Normalize powers
//            double max = Math.max(1.0, Math.max(
//                    Math.abs(frontLeftPower),
//                    Math.max(Math.abs(backLeftPower),
//                            Math.max(Math.abs(frontRightPower),
//                                    Math.abs(backRightPower)))
//            ));
//
//            frontLeftMotor.setPower(frontLeftPower / max);
//            backLeftMotor.setPower(backLeftPower / max);
//            frontRightMotor.setPower(frontRightPower / max);
//            backRightMotor.setPower(backRightPower / max);



        }
    }
}
