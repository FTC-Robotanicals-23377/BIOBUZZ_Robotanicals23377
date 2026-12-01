package org.firstinspires.ftc.teamcode.drive;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.localization.TwoTrackingWheelLocalizer;
import com.acmerobotics.roadrunner.trajectory.Trajectory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.util.Encoder;

import java.util.Arrays;
import java.util.List;

@Config
public class TwoWheelTrackingLocalizer extends LinearOpMode {
    public static double TICKS_PER_REV = 2000;   // TODO: your pod's encoder ticks per rev
    public static double WHEEL_RADIUS = 0.689;   // inches (35 mm wheel = 17.5 mm radius)
    public static double GEAR_RATIO = 1;         // 1 for direct-drive pods

    // Parallel pod: 20.8 mm left, 108.154 mm behind center
    public static double PARALLEL_X = -108.154 / 25.4;
    public static double PARALLEL_Y = 20.8 / 25.4;

    // Perpendicular pod: 40.14 mm right, 8.304 mm ahead of center
    public static double PERPENDICULAR_X = 8.304 / 25.4;
    public static double PERPENDICULAR_Y = -40.14 / 25.4;

    private Encoder parallelEncoder, perpendicularEncoder;
    private SampleMecanumDrive drive;

    public TwoWheelTrackingLocalizer(HardwareMap hardwareMap, SampleMecanumDrive drive) {
//        super(Arrays.asList(
//                new Pose2d(PARALLEL_X, PARALLEL_Y, 0),
//                new Pose2d(PERPENDICULAR_X, PERPENDICULAR_Y, Math.toRadians(90))
//        ));

        this.drive = drive;

        // TODO: use the names from your robot configuration
        parallelEncoder = new Encoder(hardwareMap.get(DcMotorEx.class, "parallelEncoder"));
        perpendicularEncoder = new Encoder(hardwareMap.get(DcMotorEx.class, "perpendicularEncoder"));

        // TODO: flip these if a pod counts the wrong way (see testing below)
        // parallelEncoder.setDirection(Encoder.Direction.REVERSE);
        // perpendicularEncoder.setDirection(Encoder.Direction.REVERSE);

    }

    @Override
    public void runOpMode () {
        SampleMecanumDrive drive = new SampleMecanumDrive(hardwareMap);

        Trajectory myTrajectory = drive.trajectoryBuilder(new Pose2d())
                .strafeRight(10)
                .forward(5)
                .build();

        waitForStart();

        if (isStopRequested()) return;

        drive.followTrajectory(myTrajectory);


    }
    public static double encoderTicksToInches(double ticks) {
        return WHEEL_RADIUS * 2 * Math.PI * GEAR_RATIO * ticks / TICKS_PER_REV;
    }


    public double getHeading() {
        return drive.getRawExternalHeading();
    }

    public Double getHeadingVelocity() {
        return drive.getExternalHeadingVelocity();
    }


    public List<Double> getWheelPositions() {
        return Arrays.asList(
                encoderTicksToInches(parallelEncoder.getCurrentPosition()),
                encoderTicksToInches(perpendicularEncoder.getCurrentPosition())
        );
    }

    public List<Double> getWheelVelocities() {
        return Arrays.asList(
                encoderTicksToInches(parallelEncoder.getCorrectedVelocity()),
                encoderTicksToInches(perpendicularEncoder.getCorrectedVelocity())
        );
    }
}