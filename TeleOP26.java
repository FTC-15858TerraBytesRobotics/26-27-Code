{

    private boolean carsoualRunning = false;
    private boolean catapultRunning = false;
    private boolean lastCatapultButton = false;
    public SubSystem26 subsystem26 = new SubSystem26();
    private double motorSpeed = 1;
    private double RPMShot = -75;
    private double RPMReturn = 72;

    // Intake variables
    private double intakePower = 0.0;
    private double savedIntakePower = 0.0;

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

        boolean Carbutton = gamepad2.a;
        if (Carbutton && !lastCatapultButton && !catapultRunning) {
            subsystem26.intake.carouselMotor.setPower(.50);


            int current = subsystem26.intake.carouselMotor.getCurrentPosition();

            subsystem26.intake.carouselMotor.setTargetPosition(current + 45);

            subsystem26.intake.carouselMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            carsoualRunning = true;
        }
        else {
            carsoualRunning = false;
        }
    }

    private void runAutomaticCatapult() {
        boolean Catabutton = gamepad2.b;
        boolean CatabuttonRelease = gamepad2.x;

        if (Catabutton) {
            subsystem26.catapult.catapultMotor.setPower(1);

            int current = subsystem26.catapult.catapultMotor.getCurrentPosition();

            subsystem26.catapult.catapultMotor.setTargetPosition((int) (current + RPMShot));

            subsystem26.catapult.catapultMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            catapultRunning = true;
        }

        lastCatapultButton = CatabuttonRelease;

        if (lastCatapultButton) {

            int current = subsystem26.catapult.catapultMotor.getCurrentPosition();

            subsystem26.catapult.catapultMotor.setZeroPowerBehavior(subsystem26.catapult.catapultMotor.getZeroPowerBehavior());
            
            subsystem26.catapult.catapultMotor.setPower();

            subsystem26.catapult.catapultMotor.setTargetPosition((int) (current + RPMReturn));

            subsystem26.catapult.catapultMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            
            catapultRunning = false;
        }
    }
}
