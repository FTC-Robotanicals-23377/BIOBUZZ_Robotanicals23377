package org.firstinspires.ftc.teamcode.teleop;

// Paste the FIRST copyright comment from original file here

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "Robot TeleOp V2")
public class RobotTeleopV2 extends OpMode {
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;

    private DcMotorEx intakeMotor;
    private DcMotorEx flywheelMotor;
    private DcMotorEx launcherMotor;

    private Servo intakeServo;
    private NormalizedColorSensor colorSensor;
    private IMU imu;

    @Override
    public void init() {
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        backLeftDrive = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        backRightDrive = hardwareMap.get(DcMotorEx.class, "back_right_drive");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake_motor");
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel_motor");
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcher_motor");

        intakeServo = hardwareMap.get(Servo.class, "intake_servo");
        intakeServo.setPosition(0.0);

        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "color_sensor");

        imu = hardwareMap.get(IMU.class, "imu");
        // Change these to match how the hub is mounted on your robot
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.LEFT)));
        imu.resetYaw();
    }

    @Override
    public void loop() {
        drive();
        controlMechanisms();
        showColor();
    }

    // Left stick: move relative to the field. Right stick: turn (takes priority).
    // Hold right trigger for robot-relative. Press Y to reset "forward".
    private void drive() {
        if (gamepad1.y) {
            imu.resetYaw();
        }

        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double turn = gamepad1.right_stick_x;
        double yaw = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        if (gamepad1.right_trigger < 0.5) {
            // Rotate the joystick direction by the robot's heading
            double theta = Math.atan2(forward, right) - yaw;
            double r = Math.hypot(forward, right);
            forward = r * Math.sin(theta);
            right = r * Math.cos(theta);
        }

        // Start from 0 each loop before applying joystick movement
        stopDriving();

        if (Math.abs(turn) > 0.2) {
            if (turn > 0) {
                turnRight();
            } else {
                turnLeft();
            }
        } else if (Math.hypot(forward, right) > 0.2) {
            // Combine forward/backward and strafing based on joystick push
            if (forward > 0) {
                addForwardPower(Math.abs(forward));
            } else {
                addBackwardPower(Math.abs(forward));
            }

            if (right > 0) {
                addStrafeRightPower(Math.abs(right));
            } else {
                addStrafeLeftPower(Math.abs(right));
            }

            limitMaxSpeed(0.40);
        }

        telemetry.addData("Heading (deg)", Math.toDegrees(yaw));
    }

    // --- Movement Methods ---

    private void addForwardPower(double amount) {
        frontLeftDrive.setPower(frontLeftDrive.getPower() + (0.35 * amount));
        backLeftDrive.setPower(backLeftDrive.getPower() + (0.40 * amount));
        frontRightDrive.setPower(frontRightDrive.getPower() + (0.35 * amount));
        backRightDrive.setPower(backRightDrive.getPower() + (0.35 * amount));
    }

    private void addBackwardPower(double amount) {
        frontLeftDrive.setPower(frontLeftDrive.getPower() + (-0.35 * amount));
        backLeftDrive.setPower(backLeftDrive.getPower() + (-0.40 * amount));
        frontRightDrive.setPower(frontRightDrive.getPower() + (-0.35 * amount));
        backRightDrive.setPower(backRightDrive.getPower() + (-0.35 * amount));
    }

    private void addStrafeRightPower(double amount) {
        frontLeftDrive.setPower(frontLeftDrive.getPower() + (0.35 * amount));
        backLeftDrive.setPower(backLeftDrive.getPower() + (-0.35 * amount));
        frontRightDrive.setPower(frontRightDrive.getPower() + (0.35 * amount));
        backRightDrive.setPower(backRightDrive.getPower() + (-0.35 * amount));
    }

    private void addStrafeLeftPower(double amount) {
        frontLeftDrive.setPower(frontLeftDrive.getPower() + (-0.35 * amount));
        backLeftDrive.setPower(backLeftDrive.getPower() + (0.35 * amount));
        frontRightDrive.setPower(frontRightDrive.getPower() + (-0.35 * amount));
        backRightDrive.setPower(backRightDrive.getPower() + (0.35 * amount));
    }

    private void turnRight() {
        frontLeftDrive.setPower(0.35);
        backLeftDrive.setPower(0.35);
        frontRightDrive.setPower(-0.35);
        backRightDrive.setPower(-0.35);
    }

    private void turnLeft() {
        frontLeftDrive.setPower(-0.35);
        backLeftDrive.setPower(-0.35);
        frontRightDrive.setPower(0.35);
        backRightDrive.setPower(0.35);
    }

    private void stopDriving() {
        frontLeftDrive.setPower(0);
        backLeftDrive.setPower(0);
        frontRightDrive.setPower(0);
        backRightDrive.setPower(0);
    }

    // Keeps the robot from exceeding maxSpeed when driving diagonally
    private void limitMaxSpeed(double maxSpeed) {
        double fl = frontLeftDrive.getPower();
        double bl = backLeftDrive.getPower();
        double fr = frontRightDrive.getPower();
        double br = backRightDrive.getPower();

        double highest = Math.max(
                Math.max(Math.abs(fl), Math.abs(bl)),
                Math.max(Math.abs(fr), Math.abs(br))
        );

        if (highest > maxSpeed) {
            double scale = maxSpeed / highest;
            frontLeftDrive.setPower(fl * scale);
            backLeftDrive.setPower(bl * scale);
            frontRightDrive.setPower(fr * scale);
            backRightDrive.setPower(br * scale);
        }
    }

    private void controlMechanisms() {
        // Intake: B = on, left bumper = off
        if (gamepad2.b) {
            intakeMotor.setPower(1.0);
        }
        if (gamepad2.left_bumper) {
            intakeServo.setPosition(0.0);
            intakeMotor.setPower(0.0);
        }

        // X = flywheel on, A = launcher on, right bumper = both off
        if (gamepad2.x) {
            flywheelMotor.setPower(-0.6);
        }
        if (gamepad2.a) {
            launcherMotor.setPower(-0.7);
        }
        if (gamepad2.right_bumper) {
            flywheelMotor.setPower(0.0);
            launcherMotor.setPower(0.0);
        }
    }

    private void showColor() {
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        float alpha = colors.alpha;

        if (alpha <= 0.02) { // nothing close enough to read
            telemetry.addData("Status", "No object detected by sensor");
            return;
        }

        float red = colors.red / alpha;
        float green = colors.green / alpha;
        float blue = colors.blue / alpha;

        String detected = "Unknown";
        if (red > 0.035 && green > 0.035 && blue < 0.025) {
            detected = "Yellow";
        } else if (red > green && red > blue) {
            detected = "Red";
        } else if (blue > red && blue > green) {
            detected = "Blue";
        } else if (green > red && green > blue) {
            detected = "Green";
        }

        telemetry.addData("Detected Color", detected);
        telemetry.addData("Norm Red", red);
        telemetry.addData("Norm Green", green);
        telemetry.addData("Norm Blue", blue);
    }
}