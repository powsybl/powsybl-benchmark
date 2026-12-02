# PowSyBl benchmark

## Benchmark configuration

All the benchmark results presented here were obtained on the same hardware and software configuration:

| Component      | Specification                        |
|----------------|--------------------------------------|
| Hardware model | Dell Precision 5680                  |
| Processor      | 13th Gen Intel(R) Core(TM) i7-13700H |
| RAM            | 32 Go                                |
| OS             | Ubuntu 22.04 LTS                     |

Execution is done on a single core, there is no code parallelization, and the results are in `ms/op` unless explicitly stated.
Comparison is done with the previous version of the PowSyBl dependencies, and the percentage of performance change is indicated in parentheses.
Both benchmarks are ran the same day, to avoid any performance variation due to the hardware or software configuration and/or aging.

## Load flow benchmark

Load flow benchmark has been done using [JMH](https://github.com/openjdk/jmh) framework and [Open Load Flow v2.4.0](https://github.com/powsybl/powsybl-open-loadflow/releases/tag/v2.4.0). 
More load flow engines will be added later.

Six networks of various sizes have been used: 

- 3 classical IEEE networks: 14, 118, and 300 buses.
- 2 networks coming from [Matpower toolbox](https://matpower.org/): RTE 1888 buses (EHV French system) and RTE 6515 buses (full EVH + HV French system).
- ENTSOE [RealGrid network v3.0.3](https://www.entsoe.eu/Documents/CIM_documents/Grid_Model_CIM/CGMES_ConformityAssessmentScheme_TestConfigurations_v3-0-3.zip).

Three different load flow parameters sets have been tested:

- a basic one: this is the most basic configuration we can use for a load flow, so just a Newton-Raphson run without any outer loop.
- a standard one: slack bus is distributed and generator reactive limits are taken into account.
- a standard one with the reactive limits not used

| Network  | Basic parameters   | Standard parameters | Standard parameters <br/>with reactive limits not used |
|----------|--------------------|---------------------|--------------------------------------------------------|
| IEEE 14  | 0,16 ms/op (+2%)   | 0,19 ms/op (0%)     | 0,18 ms/op (+1%)                                       |
| IEEE 118 | 1,32 ms/op (-2%)   | 1,87 ms/op (+1%)    | 1,49 ms/op (+1%)                                       |
| IEEE 300 | 3,03 ms/op (0%)    | 5,27 ms/op (+1%)    | 3,60 ms/op (0%)                                        |
| RTE 1888 | 22,20 ms/op (-1%)  | 27,91 ms/op (+1%)   | 23,83 ms/op (-1%)                                      |
| RTE 6515 | 106,37 ms/op (+2%) | 180,61 ms/op (-1%)  | 119,02 ms/op (-1%)                                     |
| RealGrid | 107,28 ms/op (+2%) | 168,47 ms/op (+1%)  | 126,07 ms/op (0%)                                      |

_Note: those results are for the v2026.2.1 version, compared to the v2026.2.0 version._

## Security analysis benchmark

### Mono-thread security analysis benchmark

Security analysis benchmark has been done with the IEEE networks, the RTE 1888 buses and RTE 6515 buses networks, and
ENTSOE RealGrid network. The same load flow parameters sets as for load flow benchmark have been used. At most, 1000 
contingencies have been sequentially simulated for each of the analyses (taking the first 1000 existing lines of the network).

The results here are the duration per contingency.

| Network  | Contingencies | Basic parameters | Standard parameters | Standard parameters <br/>with reactive limits not used |
|----------|---------------|------------------|---------------------|--------------------------------------------------------|
| IEEE 14  | 17            | 0,06 ms/op (+1%) | 0,12 ms/op (0%)     | 0,09 ms/op (-1%)                                       |
| IEEE 118 | 177           | 0,22 ms/op (+2%) | 0,52 ms/op (0%)     | 0,31 ms/op (+1%)                                       |
| IEEE 300 | 304           | 0,80 ms/op (0%)  | 1,93 ms/op (0%)     | 1,07 ms/op (-1%)                                       |
| RTE 1888 | 1000          | 4,40 ms/op (0%)  | 7,38 ms/op (0%)     | 5,53 ms/op (+1%)                                       |
| RTE 6515 | 1000          | 17,77 ms/op (0%) | 27,24 ms/op (0%)    | 20,38 ms/op (+1%)                                      |

_Note: those results are for the v2026.2.1 version, compared to the v2026.2.0 version._

Contingency propagation is disabled for networks without any openable breaker. For the RealGrid network, whose
node-breaker voltage levels have no switch able to stop the propagation, each contingency would otherwise disconnect
almost the whole network. The results below were obtained with contingency propagation enabled and have to be
regenerated.

| Network  | Contingencies | Basic parameters | Standard parameters | Standard parameters <br/>with reactive limits not used |
|----------|---------------|------------------|---------------------|--------------------------------------------------------|
| RealGrid | 1000          | 635,96 ms/op     | 547,45 ms/op        | 547,05 ms/op                                           |

_Note: those results are for the v2026.2.0 version_

### Multi-thread security analysis benchmark

Security analysis benchmark has been done with the RTE 6515 buses network, the standard load flow parameters set and limited to 500
contingencies.

| Network  | 1 thread        | 2 threads           | 4 threads           | 8 threads           |
|----------|-----------------|---------------------|---------------------|---------------------|
| RTE 6515 | 14.60 (1.00)    | 8.23 (0.89)         | 5.03 (0.73)         | 4.00 (0.46)         |

_Note: those results are for the v2025.3.2 version_

### Influence of the `-Xmx` parameter

Using the same configuration as the multi-thread benchmark, the influence of the `-Xmx` parameter on the performance has 
been measured.

The following table shows the performance of the multi-thread benchmark with different values of `-Xmx` (given in s/op),
and the parallelization efficiency (equals to `(T₁ / Tₙ) / n)`.

| Xmx value | 1 thread      | 2 threads     | 4 threads    | 8 threads    |
|-----------|---------------|---------------|--------------|--------------|
| 128M      | Failed        | Failed        | Failed       | Failed       |
| 256M      | 14.33 (1.00)  | 9.07 (0.79)   | Failed       | Failed       |
| 512M      | 14.57 (1.00)  | 8.35 (0.87)   | 5.70 (0.64)  | Failed       |
| 1G        | 14.12 (1.00)  | 8.64 (0.82)   | 5.22 (0.68)  | 4.42 (0.40)  |
| 2G        | 15.26 (1.00)  | 8.75 (0.87)   | 5.25 (0.73)  | 4.25 (0.45)  |
| 4G        | 14.96 (1.00)  | 8.89 (0.84)   | 5.06 (0.74)  | 4.02 (0.47)  |
| 8G        | 15.12 (1.00)  | 8.73 (0.87)   | 5.05 (0.75)  | 4.07 (0.47)  |
| Undefined | 15.17 (1.00)  | 8.70 (0.87)   | 5.07 (0.75)  | 4.15 (0.46)  |

The failures are due to insufficient memory (Out-of-memory error).

_Note: those results are for the v2025.3.2 version_

## Sensitivity analysis benchmark

Sensitivity analysis benchmark has been done with the IEEE networks, the RTE 1888 buses and RTE 6515 buses networks, and
ENTSOE RealGrid network. The same load flow parameters sets as for load flow benchmark have been used.

At most, 1000 contingencies have been simulated for each of the analyses (taking the first 1000 lines of the network).
For each contingency, at most 10,000 factors are computed. Factors computed are the branch flow per injection increase. All 
permutations are computed and only the first 10,000 are selected.

This table presents the average execution time per contingency and factors for all networks and parameters sets.

| Network  | Contingencies | Basic parameters  | Standard parameters | Standard parameters <br/>with reactive limits not used |
|----------|---------------|-------------------|---------------------|--------------------------------------------------------|
| IEEE 14  | 17            | 0,08 ms/op (0%)   | 0,15 ms/op (-1%)    | 0,11 ms/op (0%)                                        |
| IEEE 118 | 177           | 3,45 ms/op (-1%)  | 3,89 ms/op (0%)     | 3,61 ms/op (0%)                                        |
| IEEE 300 | 304           | 4,19 ms/op (+3%)  | 5,34 ms/op (+1%)    | 4,51 ms/op (0%)                                        |
| RTE 1888 | 1000          | 9,62 ms/op (-2%)  | 12,65 ms/op (-1%)   | 10,93 ms/op (0%)                                       |
| RTE 6515 | 1000          | 25,68 ms/op (0%)  | 36,84 ms/op (+1%)   | 28,52 ms/op (+2%)                                      |
| RealGrid | 1000          | 23,68 ms/op (+2%) | 27,85 ms/op (-1%)   | 25,40 ms/op (0%)                                       |

_Note: those results are for the v2026.2.1 version, compared to the v2026.2.0 version._

## Running the benchmarks

Build the project using Maven:

```
mvn clean verify
```

Use the self-contained executable JAR, which holds the benchmarks and all essential JMH infrastructure code:

```
java -jar target/benchmark.jar
```

To run specific benchmarks, you can:
- add the benchmark(s) class name as a parameter to the JAR command line
- add the benchmark(s) method name as a parameter to the JAR command line
- add a regex as a parameter to the JAR command line

**Examples:**
```
# Run everything in the MultiThreadSecurityAnalysisBenchmark class
java -jar target/benchmark.jar MultiThreadSecurityAnalysisBenchmark

# This will run only benchmarks that contain "1G" or "2G" in their name
java -jar target/benchmark.jar "1G|2G"

# This will run all the IIDM serialization benchmarks (XML, JSON and Binary)
java -jar target/benchmark.jar NetworkSerializationBenchmark

# This will only run the Xmx1G benchmark
java -jar target/benchmark.jar XmxSecurityAnalysisBenchmark.runXmx1G
```

To run only the benchmarks used for the release, use the following command:

```
java -jar target/benchmark.jar --release
```

To get a list of all available flags, run:
```
java -jar target/benchmark.jar --help
```

### Using JMH options

JMH options can be passed **after the benchmark names**. For example, to run a benchmark with a profiler, you can use the following command:

```
java -jar target/benchmark.jar MultiThreadSecurityAnalysisBenchmark -prof gc
```

This will run the `MultiThreadSecurityAnalysisBenchmark` with a GC profiler.

> _The JMH options have to be passed after the benchmark names, otherwise they will be ignored. All the arguments
> following the first JMH option are passed to JMH as is (e.g. `-jvmArgsAppend -Dfoo=bar`), so the options of the
> benchmark runner have to be passed before the JMH options._

### Comparing two dependency versions

The `compare_versions.sh` script builds the benchmark JAR twice with different Maven property values (typically
dependency versions), runs the same benchmarks with the baseline then the candidate JAR, and compares the candidate
results with the baseline ones.

```
./compare_versions.sh --baseline powsybl-core.version=7.4.0 --candidate powsybl-core.version=7.4.3 -- LoadFlowBenchmark
```

- `--baseline` and `--candidate` can be repeated to override several properties (e.g. `powsybl-open-loadflow.version`).
- Everything after `--` is passed to the benchmark JAR (benchmark names, `--release`, JMH options...).
- Results are written in `version_comparison/<timestamp>/baseline` and `version_comparison/<timestamp>/candidate`
  (use `--output-dir` to change it). The Markdown files of the candidate directory contain the comparison with the baseline.
- Use `--skip-tests` to skip unit tests during the builds and `--pause <seconds>` to change the cool-down pause
  between the two runs (30 s by default). Run `./compare_versions.sh --help` for details.

> _The selected versions must be compatible with the benchmark sources, otherwise the build fails._

### Comparing two branches of powsybl-benchmark

The `compare_branches.sh` script works the same way, but builds the benchmark JAR from two git refs (branches, tags or
commits) instead of two property values. Each ref is built in a temporary git worktree, so the current checkout and
its uncommitted changes are left untouched.

```
./compare_branches.sh --baseline main --candidate my-fix-branch -- LoadFlowBenchmark
```

The `--output-dir`, `--skip-tests` and `--pause` options are the same as for `compare_versions.sh`.
Run `./compare_branches.sh --help` for details.
