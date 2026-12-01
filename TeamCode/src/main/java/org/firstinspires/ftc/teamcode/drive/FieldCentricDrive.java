package org.firstinspires.ftc.teamcode.drive;

import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.geometry.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.trajectorysequence.TrajectorySequence;

@Autonomous(name = "SampleAuto")
public class FieldCentricDrive extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        SampleMecanumDrive drive = new SampleMecanumDrive(hardwareMap);

        Pose2d beginPose = new Pose2d(0, 0, Math.toRadians(270));
        drive.setPoseEstimate(beginPose);

        TrajectorySequence path = drive.trajectorySequenceBuilder(beginPose)
                .splineToSplineHeading(new Pose2d(40, 0, Math.toRadians(180)), Math.toRadians(270))
                .splineToConstantHeading(new Vector2d(40, -48), Math.toRadians(0))
                .lineToLinearHeading(new Pose2d(0, 0, Math.toRadians(90)))
                .build();

        waitForStart();

        if (isStopRequested()) return;

        drive.followTrajectorySequence(path);
    }
}
