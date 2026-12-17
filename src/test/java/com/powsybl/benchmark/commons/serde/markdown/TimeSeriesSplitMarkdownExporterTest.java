/**
 * Copyright (c) 2026, RTE (https://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */
package com.powsybl.benchmark.commons.serde.markdown;

import com.powsybl.benchmark.commons.serde.BenchmarkTestUtils;
import org.openjdk.jmh.results.RunResult;

import java.util.List;
import java.util.Map;

/**
 * @author Nicolas Rol {@literal <nicolas.rol at rte-france.com>}
 */
public class TimeSeriesSplitMarkdownExporterTest extends AbstractMarkdownSerializerTest {

    @Override
    protected List<RunResult> buildResults() {
        String benchName = getBenchClass() + ".split";

        return List.of(
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "false", "100", "1000"), 1.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "false", "100", "10000"), 2.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "false", "100", "100000"), 3.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "false", "1000", "1000"), 4.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "false", "1000", "10000"), 5.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "false", "1000", "100000"), 6.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "true", "100", "1000"), 7.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "true", "100", "10000"), 8.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "true", "100", "100000"), 9.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "true", "1000", "1000"), 10.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "true", "1000", "10000"), 11.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("SINGLE_CHUNK", "true", "1000", "100000"), 12.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "false", "100", "1000"), 13.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "false", "100", "10000"), 14.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "false", "100", "100000"), 15.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "false", "1000", "1000"), 16.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "false", "1000", "10000"), 17.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "false", "1000", "100000"), 18.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "true", "100", "1000"), 19.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "true", "100", "10000"), 20.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "true", "100", "100000"), 21.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "true", "1000", "1000"), 22.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "true", "1000", "10000"), 23.0),
            BenchmarkTestUtils.mockRunResult(benchName, params("FRAGMENTED", "true", "1000", "100000"), 24.0)
        );
    }

    @Override
    protected String getBenchClass() {
        return "SplitPerfBenchmark";
    }

    @Override
    protected List<String> getResourcePaths() {
        return List.of("/timeseries-split-report.md");
    }

    @Override
    protected List<String> getResourceWithBaselinePaths() {
        return List.of("/timeseries-split-report-with-baseline.md");
    }

    @Override
    protected List<String> getResourceWithBaselineAndColorsPaths() {
        return List.of("/timeseries-split-report-with-baseline-and-colors.md");
    }

    private Map<String, String> params(String layout, String compressed, String newChunkSize, String size) {
        return Map.of("layout", layout, "compressed", compressed, "newChunkSize", newChunkSize, "size", size);
    }
}
