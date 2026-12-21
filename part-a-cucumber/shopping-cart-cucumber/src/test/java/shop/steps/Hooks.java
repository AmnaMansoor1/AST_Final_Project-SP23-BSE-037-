package shop.steps;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;

public class Hooks {

    private final World world;

    // PicoContainer injects the same World instance
    public Hooks(World world) {
        this.world = world;
    }

    // Runs before every scenario
    @Before
    public void beforeScenario() {
        world.startScenario();

        System.out.println("Starting a fresh shopping cart scenario");
    }

    // Runs after every scenario
    @After
    public void afterScenario() {
        world.cleanUp();

        System.out.println("Shopping cart scenario completed and cleaned up");
    }

    // Runs after every step
    @AfterStep
    public void afterStep(Scenario scenario) {

        if (scenario.isFailed()) {

            scenario.log(
                    "A step failed in scenario: " + scenario.getName()
            );

            if (world.getLastException() != null) {

                scenario.log(
                        "Captured exception: "
                                + world.getLastException().getMessage()
                );
            }
        }
    }
}
