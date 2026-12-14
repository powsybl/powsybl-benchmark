/**
 * Copyright (c) 2026, Elia Group (http://www.eliagroup.eu)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */
package com.powsybl.benchmark.serialization.state;

import com.powsybl.cgmes.conversion.CgmesExport;
import com.powsybl.cgmes.conversion.export.CgmesExportContext;
import com.powsybl.cgmes.conversion.export.SshExportedIdentifiables.UnsupportedChangeBehavior;
import com.powsybl.cgmes.conversion.export.SteadyStateHypothesisExport;
import com.powsybl.cgmes.extensions.CgmesMetadataModels;
import com.powsybl.cgmes.model.CgmesMetadataModel;
import com.powsybl.cgmes.model.CgmesSubset;
import com.powsybl.commons.datasource.MemDataSource;
import com.powsybl.commons.exceptions.UncheckedXmlStreamException;
import com.powsybl.commons.xml.XmlUtil;
import com.powsybl.iidm.network.Generator;
import com.powsybl.iidm.network.Load;
import com.powsybl.iidm.network.Network;
import com.powsybl.iidm.network.NetworkEventRecorder;
import com.powsybl.iidm.network.events.NetworkEvent;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/**
 * Two SSH difference models of a network: A changes 15% of the loads and of the generators, and B undoes A.
 * The receiver applies A and B in turn, so each update gives the same work.
 *
 * @author Marcos de Miguel {@literal <demiguelm at aia.es>}
 */
public class CgmesDifference {

    private static final double CHANGED_FRACTION = 0.15;
    private static final String DIFFERENCE_FILE = "difference_SSH.xml";

    private final Network sender;
    private final Network receiver;
    private final String baseId;
    private final String differenceAId;
    private final List<NetworkEvent> differenceAEvents;
    private final byte[] differenceA;
    private final byte[] differenceB;
    private boolean differenceAApplied;

    /**
     * Writes the network to the CGMES file and reads it twice, as the sender and as the receiver of the differences.
     */
    public CgmesDifference(Network network, Properties properties, Path cgmesFile) {
        network.write("CGMES", properties, cgmesFile);
        sender = Network.read(cgmesFile);
        receiver = Network.read(cgmesFile);
        baseId = sender.getExtension(CgmesMetadataModels.class)
            .getModelForSubset(CgmesSubset.STEADY_STATE_HYPOTHESIS).orElseThrow().getId();
        differenceAId = "urn:uuid:" + UUID.randomUUID();

        // The export of A needs the sender after A, so B is written first
        differenceAEvents = recordChange(1.0);
        List<NetworkEvent> differenceBEvents = recordChange(-1.0);
        differenceB = toBytes(differenceBEvents, baseId, differenceAId);
        change(sender, 1.0);
        differenceA = toBytes(differenceAEvents, differenceAId, baseId);
    }

    /**
     * Updates the receiver with A, or with B if the receiver has A.
     */
    public Network update() {
        MemDataSource dataSource = new MemDataSource();
        dataSource.putData(DIFFERENCE_FILE, differenceAApplied ? differenceB : differenceA);
        receiver.update(dataSource);
        differenceAApplied = !differenceAApplied;
        return receiver;
    }

    /**
     * Exports A from the sender to the file. The export does not change the sender.
     */
    public void write(Path file) {
        try (OutputStream os = Files.newOutputStream(file)) {
            write(differenceAEvents, differenceAId, baseId, os);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private List<NetworkEvent> recordChange(double delta) {
        NetworkEventRecorder recorder = new NetworkEventRecorder();
        sender.addListener(recorder);
        change(sender, delta);
        sender.removeListener(recorder);
        return List.copyOf(recorder.getEvents());
    }

    private static void change(Network network, double delta) {
        List<Load> loads = network.getLoadStream().toList();
        loads.subList(0, changedCount(loads.size())).forEach(load -> load.setP0(load.getP0() + delta));
        List<Generator> generators = network.getGeneratorStream().toList();
        generators.subList(0, changedCount(generators.size()))
            .forEach(generator -> generator.setTargetP(generator.getTargetP() + delta));
    }

    private static int changedCount(int size) {
        return (int) Math.round(size * CHANGED_FRACTION);
    }

    private byte[] toBytes(List<NetworkEvent> events, String id, String supersedes) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        write(events, id, supersedes, os);
        return os.toByteArray();
    }

    private void write(List<NetworkEvent> events, String id, String supersedes, OutputStream os) {
        CgmesExportContext context = new CgmesExportContext(sender).setSshDifferenceEvents(events, UnsupportedChangeBehavior.FAIL);
        CgmesMetadataModel header = CgmesExport.initializeModelForExport(sender, CgmesSubset.STEADY_STATE_HYPOTHESIS, context, true, true);
        header.setId(id);
        header.clearSupersedes();
        header.addSupersedes(supersedes);
        try {
            XMLStreamWriter writer = XmlUtil.initializeWriter(true, "    ", os);
            SteadyStateHypothesisExport.write(sender, writer, context, header);
            writer.close();
        } catch (XMLStreamException e) {
            throw new UncheckedXmlStreamException(e);
        }
    }
}
