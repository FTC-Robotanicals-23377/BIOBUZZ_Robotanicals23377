package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;

@TeleOp(name = "Limelight testing")
public class limelightTesting extends OpMode {
    private static final int APRILTAG_SLOT = 1; // matches your april_tags pipeline
    private static final int MIN_BIOBUZZ_ID = 30;
    private static final int MAX_BIOBUZZ_ID = 45;

    // goBILDA Yellow Jacket (~2,800 TPS theoretical max; capped at 2,200 TPS for PIDF headroom)
    private static final double MAX_SAFE_TPS = 2200.0;
    private static final double[] DIST_METERS = {1.0, 1.5, 2.0, 2.5, 3.0};
    private static final double[] SHOOTER_TPS = {500, 700, 900, 1100, 1300};

    private Limelight3A limelight;
    private DcMotorEx intakeMotor;
    private DcMotorEx flywheelMotor;
    private DcMotorEx launcherMotor;

    private Servo intakeServo;
    private final ElapsedTime lastSeenTimer = new ElapsedTime();
    private boolean hasSeenTag = false;
    private boolean wasAutoAiming = false;
    private double lastDistanceMeters = 1.5;
    private int lastTagId = -1;

    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(APRILTAG_SLOT);
        limelight.start();

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake_motor");
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel_motor");
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcher_motor");

        launcherMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        launcherMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakeServo = hardwareMap.get(Servo.class, "intake_servo");
        intakeServo.setPosition(0.2);
    }

    @Override
    public void loop() {
        LLResult llResult = limelight.getLatestResult();
        if (llResult != null && llResult.isValid() && llResult.getPipelineIndex() == APRILTAG_SLOT) {
            for (LLResultTypes.FiducialResult tag : llResult.getFiducialResults()) {
                int id = tag.getFiducialId();
                if (id >= MIN_BIOBUZZ_ID && id <= MAX_BIOBUZZ_ID) {
                    Pose3D camPose = tag.getCameraPoseTargetSpace();
                    Position pos = (camPose != null) ? camPose.getPosition() : null;
                    if (pos != null) {
                        lastDistanceMeters = Math.hypot(pos.x, pos.y);
                        lastTagId = id;
                        hasSeenTag = true;
                        lastSeenTimer.reset();
                        break;
                    }
                }
            }
        }

        double targetVelocity = interpolateVelocity(lastDistanceMeters);
        boolean tagFresh = hasSeenTag && lastSeenTimer.seconds() < 0.5;
        boolean autoAimActive = gamepad2.right_trigger > 0.1 && tagFresh;

        if (autoAimActive) {
            launcherMotor.setVelocity(targetVelocity);
        } else if (wasAutoAiming) {
            launcherMotor.setVelocity(0);
        } else {
            controlLauncherManual();
        }
        wasAutoAiming = autoAimActive;

        controlMechanisms();

        telemetry.addData("Tag ID", lastTagId);
        telemetry.addData("Tag Fresh", tagFresh);
        telemetry.addData("Distance (m)", "%.2f", lastDistanceMeters);
        telemetry.addData("Target TPS", "%.0f", targetVelocity);
        telemetry.addData("Actual TPS", "%.0f", launcherMotor.getVelocity());
    }

    @Override
    public void stop() {
        intakeMotor.setPower(0);
        flywheelMotor.setPower(0);
        launcherMotor.setVelocity(0);
        limelight.stop();
    }

    private double interpolateVelocity(double dist) {
        double rawTps;
        if (dist <= DIST_METERS[0]) {
            rawTps = SHOOTER_TPS[0];
        } else {
            int last = DIST_METERS.length - 1;
            if (dist >= DIST_METERS[last]) {
                rawTps = SHOOTER_TPS[last];
            } else {
                rawTps = SHOOTER_TPS[0];
                for (int i = 0; i < last; i++) {
                    if (dist >= DIST_METERS[i] && dist <= DIST_METERS[i + 1]) {
                        double t = (dist - DIST_METERS[i]) / (DIST_METERS[i + 1] - DIST_METERS[i]);
                        rawTps = SHOOTER_TPS[i] + t * (SHOOTER_TPS[i + 1] - SHOOTER_TPS[i]);
                        break;
                    }
                }
            }
        }
        return Range.clip(rawTps, 0.0, MAX_SAFE_TPS);
    }

    private void controlLauncherManual() {
        if (gamepad1.a) {
            launcherMotor.setVelocity(MAX_SAFE_TPS);
        } else if (gamepad1.right_bumper) {
            launcherMotor.setVelocity(0);
        }
    }

    private void controlMechanisms() {
        // Intake: G2 B = 1.0, G2 right bumper = 0.0, G1 B = -1.0
        if (gamepad2.b) {
            intakeMotor.setPower(1.0);
        } else if (gamepad2.right_bumper) {
            intakeMotor.setPower(0.0);
        } else if (gamepad1.b) {
            intakeMotor.setPower(-1.0);
        }

        // Intake servo: G2 X = 0.2, G2 Y = 0.54
        if (gamepad2.x) {
            intakeServo.setPosition(0.2);
        } else if (gamepad2.y) {
            intakeServo.setPosition(0.54);
        }

        // Flywheel + intake feed: G1 X = -0.5 & 1.0, G1 right bumper = 0.0 & 0.0
        if (gamepad1.x) {
            flywheelMotor.setPower(-0.5);
            intakeMotor.setPower(1.0);
        } else if (gamepad1.right_bumper) {
            flywheelMotor.setPower(0.0);
            intakeMotor.setPower(0.0);
        }
    }
}
