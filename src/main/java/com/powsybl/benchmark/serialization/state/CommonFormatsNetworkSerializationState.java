/**
 * Copyright (c) 2026, RTE (https://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */
package com.powsybl.benchmark.serialization.state;

import org.openjdk.jmh.annotations.Param;

/**
 * @author Dissoubray Nathan {@literal <nathan.dissoubray at rte-france.com>}
 */
public class CommonFormatsNetworkSerializationState extends AbstractNetworkSerializationState {

    public static final String CGMES_DIFF = "CGMES_DIFF";

    @Param({"XIIDM", "JIIDM", "BIIDM", "CGMES", CGMES_DIFF})
    private String format;

    private CgmesDifference cgmesDifference;

    @Override
    public void setupSpecificData() {
        setOutputPath(getOutputDir().resolve("network." + getFormat().toLowerCase()));
    }

    public String getFormat() {
        return format;
    }

    /**
     * The SSH difference models of the network, only for the format CGMES_DIFF.
     */
    public CgmesDifference getCgmesDifference() {
        return cgmesDifference;
    }

    @Override
    protected void writeTmpFile() {
        setFilePath(getTmpDir().resolve(getTmpDirPath()));
        if (CGMES_DIFF.equals(getFormat())) {
            cgmesDifference = new CgmesDifference(getNetwork(), getProperties(), getFilePath());
        } else {
            getNetwork().write(
                getFormat(),
                "CGMES".equals(getFormat()) ? getProperties() : null,
                getFilePath()
            );
        }
    }

    private String getTmpDirPath() {
        return String.format("network.%s%s",
            getFormat().toLowerCase(),
            getFormat().startsWith("CGMES") ? ".zip" : ""
        );
    }
}
