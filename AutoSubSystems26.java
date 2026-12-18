package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "AutoLeave2Park", group = "Auto")
public class AutoSubSystems26 extends LinearOpMode {
    public SubSystem26 subsystem26 =  new SubSystem26();

    // Alliance selection
    private String allianceColor = "none"; // "red" or "blue"

    public void runOpMode() {

        // --- Initialize hardware ---
        telemetry.addLine("Use D-pad LEFT for BLUE, RIGHT for RED");
        telemetry.update();

        // --- Select alliance before start ---
        while (!opModeIsActive() && !isStopRequested()) {
            if (gamepad1.dpad_left) {
                allianceColor = "blue";
            } else if (gamepad1.dpad_right) {
                allianceColor = "red";
            }
            telemetry.addData("Selected Alliance", allianceColor.equals("none") ? "None" : allianceColor.toUpperCase());
            telemetry.update();
        }

        waitForStart();

        if (opModeIsActive()) {
            subsystem26.init(hardwareMap);
            // --- Step 1: Drive forward ---
            subsystem26.drivetrain.leftFrontDrive.setPower(-.6);
            subsystem26.drivetrain.rightFrontDrive.setPower(-.6);
            subsystem26.drivetrain.leftBackDrive.setPower(-.6);
            subsystem26.drivetrain.rightBackDrive.setPower(-.6);
            sleep(2500);
        }
    }

}
