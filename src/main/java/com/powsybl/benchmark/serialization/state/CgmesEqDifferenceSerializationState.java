/**
 * Copyright (c) 2026, Elia Group (http://www.eliagroup.eu)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */
package com.powsybl.benchmark.serialization.state;

import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;

/**
 * @author Marcos de Miguel {@literal <demiguelm at aia.es>}
 */
@State(Scope.Thread)
public class CgmesEqDifferenceSerializationState extends AbstractNetworkSerializationState {

    private CgmesEqDifference cgmesEqDifference;

    @Override
    public void setupSpecificData() {
        setOutputPath(getOutputDir().resolve("difference_EQ.xml"));
    }

    public CgmesEqDifference getCgmesEqDifference() {
        return cgmesEqDifference;
    }

    @Override
    protected void writeTmpFile() {
        setFilePath(getTmpDir().resolve("network.cgmes.zip"));
        cgmesEqDifference = new CgmesEqDifference(getNetwork(), getProperties(), getFilePath());
    }
}
