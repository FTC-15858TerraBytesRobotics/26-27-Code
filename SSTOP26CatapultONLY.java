package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "SSTOP26 (AutoCatapult)", group = "LinearOpMode")
public class SSTOP26CatapultONLY extends LinearOpMode {

    private boolean catapultRunning = false;
    private boolean lastCatapultButton = false;
      private static final double TPR = 537.7/360;
    private static final int DegWanted = 65;
    private static final double CATAPULT_TICKS = TPR * DegWanted;
    private static final double CATAPULT_POWER = 1;
    public SubSystem26 subsystem26 = new SubSystem26();
    private double motorSpeed = 1;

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

            telemetry.addLine("---- Carousel ----");
            telemetry.addData("Carousel Running", catapultRunning);

            telemetry.addLine("---- Catapult ----");
            telemetry.addData("Catapult Running", catapultRunning);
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
    //SHOOTER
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
        boolean button = gamepad2.a;

        if (button && !lastCatapultButton && !catapultRunning) {

            subsystem26.catapult.catapultMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            int current = subsystem26.catapult.catapultMotor.getCurrentPosition();
            subsystem26.catapult.catapultMotor.setPower(CATAPULT_POWER);
            subsystem26.catapult.catapultMotor.setTargetPosition((int) (current + CATAPULT_TICKS));
            subsystem26.catapult.catapultMotor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
            catapultRunning = true;
        }

        lastCatapultButton = button;

        if (catapultRunning && !subsystem26.catapult.catapultMotor.isBusy()) {

            int current = subsystem26.catapult.catapultMotor.getCurrentPosition();
            subsystem26.catapult.catapultMotor.setPower(CATAPULT_POWER-.75);
            subsystem26.catapult.catapultMotor.setTargetPosition((int) (current - CATAPULT_TICKS));
            subsystem26.catapult.catapultMotor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
            catapultRunning = false;
        }
    }
}