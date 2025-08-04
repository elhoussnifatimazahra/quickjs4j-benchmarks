package org.example;

import io.roastedroot.quickjs4j.core.Engine;
import io.roastedroot.quickjs4j.core.Runner;
import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Thread)
@Fork(1)
@Warmup(iterations = 3)
@Measurement(iterations = 3)
public class CalculatorBenchmark {

    private Engine engine;
    private Runner runner;
    private Calculator calculator;

    @Setup(Level.Iteration)
    public void setup() {
        String js = """
            function add(a, b) {
                Calculator_Builtins.log("Calling add with " + a + " and " + b);
                return a + b;
            }
            function multiply(a, b) {
                Calculator_Builtins.log("Calling multiply");
                return a * b;
            }
            function divide(a, b) {
                if (b === 0) {
                    throw new Error("Divide by zero");
                }
                Calculator_Builtins.log("Dividing " + a + " / " + b);
                return a / b;
            }
            export { add, multiply, divide };
        """;

        CalculatorContext context = new CalculatorContext();
        engine = Engine.builder().build();
        runner = Runner.builder().withEngine(engine).build();
        calculator = new Calculator_Proxy(js, context);
    }

    @TearDown(Level.Iteration)
    public void tearDown() {
        runner.close();
        engine.close();
    }

    @Benchmark
    public int benchmarkAdd() {
        return calculator.add(4, 6);
    }

    @Benchmark
    public int benchmarkMultiply() {
        return calculator.multiply(3, 5);
    }

    @Benchmark
    public double benchmarkDivide() {
        return calculator.divide(10, 2);
    }
}