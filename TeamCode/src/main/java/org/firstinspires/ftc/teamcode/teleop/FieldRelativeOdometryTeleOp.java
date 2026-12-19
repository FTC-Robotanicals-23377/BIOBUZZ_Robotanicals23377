package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@TeleOp(name = "Field Relative Pinpoint Drive", group = "TeleOp")
public class FieldRelativeOdometryTeleOp extends LinearOpMode {

    // Drive Motors
    private DcMotorEx frontLeftDrive, backLeftDrive, frontRightDrive, backRightDrive;

    // goBILDA Pinpoint Odometry Computer
    private GoBildaPinpointDriver pinpoint;

    // --- POD OFFSETS IN MILLIMETERS (Update to match your robot!) ---
    // X offset: How far LEFT (+) or RIGHT (-) the forward pod is from robot center
    // Y offset: How far FORWARD (+) or BACKWARD (-) the strafe pod is from robot center
    private static final double X_POD_OFFSET_MM = -140.0;
    private static final double Y_POD_OFFSET_MM = 100.0;

    @Override
    public void runOpMode() {
        // 1. Initialize Drive Motors
        frontLeftDrive  = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        backLeftDrive   = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        backRightDrive  = hardwareMap.get(DcMotorEx.class, "back_right_drive");

        // Reversed RIGHT side so pushing forward drives forward
        frontLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // 2. Initialize Pinpoint Odometry Computer
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        // Set your pod offsets in millimeters
        pinpoint.setOffsets(X_POD_OFFSET_MM, Y_POD_OFFSET_MM, DistanceUnit.MM);

        // Set pod resolution (use goBILDA_4_BAR_POD or goBILDA_SWINGARM_POD)
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        // Flip either direction to REVERSED if X or Y counts backward when pushed
        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD
        );

        // Reset position to (0, 0) and recalibrate Pinpoint IMU (keep robot still!)
        pinpoint.resetPosAndIMU();

        telemetry.addLine("Calibrating Pinpoint... Keep robot still!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // --- A. UPDATE PINPOINT DATA ---
            pinpoint.update();

            // --- B. RESET FIELD FORWARD BUTTON ---
            // Press 'Options' / 'Start' on Gamepad 1 to re-zero heading
            if (gamepad1.options) {
                pinpoint.resetPosAndIMU();
            }

            // --- C. READ GAMEPAD 1 JOYSTICKS ---
            double driveY = -gamepad1.left_stick_y; // Forward / Backward
            double driveX = gamepad1.left_stick_x;  // Strafe Left / Right
            double turn   = gamepad1.right_stick_x; // Rotate

            // --- D. FIELD-RELATIVE KINEMATICS ---
            Pose2D pose = pinpoint.getPosition();
            double botHeading = pose.getHeading(AngleUnit.RADIANS);

            double rotX = driveX * Math.cos(-botHeading) - driveY * Math.sin(-botHeading);
            double rotY = driveX * Math.sin(-botHeading) + driveY * Math.cos(-botHeading);
            rotX = rotX * 1.1;

            double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(turn), 1.0);
            double frontLeftPower  = (rotY + rotX + turn) / denominator;
            double backLeftPower   = (rotY - rotX + turn) / denominator;
            double frontRightPower = (rotY - rotX - turn) / denominator;
            double backRightPower  = (rotY + rotX - turn) / denominator;

            // --- E. APPLY POWER TO MOTORS ---
            frontLeftDrive.setPower(frontLeftPower);
            backLeftDrive.setPower(backLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backRightDrive.setPower(backRightPower);

            // --- F. TELEMETRY ---
            telemetry.addData("Status", pinpoint.getDeviceStatus());
            telemetry.addData("Field X (in)", "%.2f", pose.getX(DistanceUnit.INCH));
            telemetry.addData("Field Y (in)", "%.2f", pose.getY(DistanceUnit.INCH));
            telemetry.addData("Heading (deg)", "%.1f", pose.getHeading(AngleUnit.DEGREES));
            telemetry.update();

            while (gamepad1.a) {
                pinpoint.update();

                frontLeftDrive.setPower(0.6);
                backLeftDrive.setPower(0.6);
                frontRightDrive.setPower(0.6);
                backRightDrive.setPower(0.6);
            }
        }
    }
}
