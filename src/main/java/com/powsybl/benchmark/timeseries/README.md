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

## Time series benchmark

Time series benchmark has been done using the [JMH](https://github.com/openjdk/jmh) framework.

### Node printing benchmark

This benchmark measures `NodeCalcPrinter.print(...)`, which traverses all the tree to
render it as an expression string. The `size` parameter is the number of nodes.

| Operation     | 1000             | 2000             | 4000             | 8000            |
|---------------|------------------|------------------|------------------|-----------------|
| Node printing | 0,04 ms/op (-1%) | 0,09 ms/op (+3%) | 0,19 ms/op (+1%) | 0,39 ms/op (0%) |

_Note: those results are for the v2026.2.1 version, compared to the v2026.2.0 version._

### Split benchmark
This benchmark measures `TimeSeries.split(list, newChunkSize)`, which slices a stored double time series
into fixed-size chunks (use case: splitting a series)

The benchmark isolates the factors that actually drive the cost:

- `size` (n): the number of points in the series.
- `newChunkSize` (k): the target size of each output chunk.
- `compressed`: whether data chunks are compressed (`CompressedDoubleDataChunk`) or uncompressed (`UncompressedDoubleDataChunk`).

**Layout**: the input chunk topology.
- `SINGLE_CHUNK`: one large chunk (uncompressed or compressed)
- `FRAGMENTED`: many single chunks (uncompressed or compressed)

| Layout       | Compressed | newChunkSize (k) | size = 1000        | size = 10000      | size = 100000      |
|--------------|------------|------------------|--------------------|-------------------|--------------------|
| SINGLE_CHUNK | false      | 100              | 0,004 ms/op (0%)   | 0,333 ms/op (-2%) | 32,318 ms/op (0%)  |
| SINGLE_CHUNK | false      | 1000             | 0,000 ms/op (-14%) | 0,036 ms/op (-3%) | 3,307 ms/op (0%)   |
| FRAGMENTED   | false      | 100              | 0,042 ms/op (0%)   | 0,431 ms/op (0%)  | 4,450 ms/op (-2%)  |
| FRAGMENTED   | false      | 1000             | 0,278 ms/op (0%)   | 2,812 ms/op (+1%) | 27,752 ms/op (-3%) |
| SINGLE_CHUNK | true       | 100              | 0,001 ms/op (+1%)  | 0,006 ms/op (-8%) | 0,047 ms/op (-4%)  |
| SINGLE_CHUNK | true       | 1000             | 0,000 ms/op (-12%) | 0,001 ms/op (+5%) | 0,006 ms/op (+10%) |
| FRAGMENTED   | true       | 100              | 0,072 ms/op (-1%)  | 0,733 ms/op (+4%) | 7,606 ms/op (+2%)  |
| FRAGMENTED   | true       | 1000             | 0,451 ms/op (+1%)  | 4,421 ms/op (-1%) | 45,096 ms/op (0%)  |

_Note: those results are for the v2026.2.1 version, compared to the v2026.2.0 version._

The algorithmic complexity of the `split` method is O(n² / k) for a single chunk and O(n * k) for fragmented chunks.
