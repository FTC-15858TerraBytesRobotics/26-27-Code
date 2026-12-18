package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "SubSystemsTeleOP26", group = "LinearOpMode")
public class TeleOP26 extends LinearOpMode {

    private boolean carsoualRunning = false;
    private boolean catapultCocked = false;
    private boolean catapultLaunch = false;
    public SubSystem26 subsystem26 = new SubSystem26();
    private double motorSpeed = 1;
    private double RPMShot = -537.7;

    // Intake variables
    private double intakePower = 0.0;
    private double savedIntakePower = 0.0;
    private boolean lastCarouselNext = false;
    private boolean lastCarouselPrev = false;

    public void runOpMode() {
        //----------------------------------------
        //TELEOP
        //----------------------------------------

        // Recall from Subsystems
        subsystem26.init(hardwareMap);

        telemetry.addLine("Ready!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            driveMecanum();
            adjustDriveSpeed();
            adjustIntake();
            adjustCarousel();
            runAutomaticCatapult();

            telemetry.addData("Drive Speed", motorSpeed);

            telemetry.addLine("---- Intake ----");
            telemetry.addData("Intake Power", intakePower);
            telemetry.addData("Saved Intake", savedIntakePower);

            telemetry.addLine("---- Carousal ----");
            telemetry.addData("Carousal Running", carsoualRunning);

            telemetry.addLine("---- Catapult ----");
            telemetry.addData("Catapult Ready", catapultCocked);
            telemetry.addData("Catapult Launching", catapultLaunch);
            telemetry.update();
        }
    }

    private void driveMecanum() {
        double drive = gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;
        subsystem26.drivetrain.driveMecanum(motorSpeed, drive, strafe, rotate);
    }

    // Drive speed control
    private void adjustDriveSpeed() {
        if (gamepad1.x) motorSpeed = 0.3;
        else if (gamepad1.y) motorSpeed = 0.6;
        else if (gamepad1.b) motorSpeed = 0.9;
        else if (gamepad1.a) motorSpeed = 1.0;
    }

    //----------------------------------------
    //INTAKE
    //----------------------------------------
    // Intake control
    private void adjustIntake() {

        double live = -gamepad2.left_stick_y;
        subsystem26.intake.adjustIntake(intakePower);

        // Live control when stick is moved
        if (Math.abs(live) > 0.05) {
            intakePower = live;
        }

        // Save intake power with left trigger
        if (gamepad2.left_trigger > 0.5) {
            savedIntakePower = intakePower;
        }

        // When stick released, use saved power
        if (Math.abs(live) <= 0.05) {
            intakePower = savedIntakePower;
        }
    }

    //----------------------------------------
    // Shooter control (67% manual response)

    private void adjustCarousel() {
        boolean next = gamepad2.x;
        boolean prev = gamepad2.b;

            if (next && !lastCarouselNext) {
                subsystem26.intake.indexCarousel(1);
            }
            if (prev && !lastCarouselPrev) {
                subsystem26.intake.indexCarousel(-1);
            }

            lastCarouselNext = next;
            lastCarouselPrev = prev;

            if (gamepad2.dpad_right) subsystem26.intake.nudgeCarousel(1);
            if (gamepad2.dpad_left)  subsystem26.intake.nudgeCarousel(-1);

            subsystem26.intake.updateCarousel();
    }

    private void runAutomaticCatapult() {
        boolean Catabutton = gamepad2.a;
        boolean CatabuttonRelease = gamepad2.y;

        if (Catabutton) {
            subsystem26.catapult.catapultMotor.setPower(.75);
            int current = subsystem26.catapult.catapultMotor.getCurrentPosition();
            subsystem26.catapult.catapultMotor.setTargetPosition((int) (current + RPMShot));
            subsystem26.catapult.catapultMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            catapultCocked = true;
            catapultLaunch = false;
        }

        if (CatabuttonRelease) {
            subsystem26.catapult.catapultMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            subsystem26.catapult.catapultMotor.setPower(0);
            subsystem26.catapult.catapultMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            catapultCocked = false;
            catapultLaunch = true;
        }
    }
}
