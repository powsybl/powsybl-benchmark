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
import com.powsybl.cgmes.conversion.export.EquipmentExport;
import com.powsybl.cgmes.conversion.export.SshExportedIdentifiables.UnsupportedChangeBehavior;
import com.powsybl.cgmes.extensions.CgmesMetadataModels;
import com.powsybl.cgmes.model.CgmesMetadataModel;
import com.powsybl.cgmes.model.CgmesSubset;
import com.powsybl.commons.datasource.MemDataSource;
import com.powsybl.commons.exceptions.UncheckedXmlStreamException;
import com.powsybl.commons.xml.XmlUtil;
import com.powsybl.iidm.network.Line;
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
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Two EQ difference models of a network: A changes the resistance and the reactance of 15% of the lines, and B undoes A.
 * The receiver applies A and B in turn, so each update gives the same work.
 *
 * @author Marcos de Miguel {@literal <demiguelm at aia.es>}
 */
public class CgmesEqDifference {

    private static final double CHANGED_FRACTION = 0.15;
    private static final String DIFFERENCE_FILE = "difference_EQ.xml";

    private final Network sender;
    private final Network receiver;
    private final String baseId;
    private final String differenceAId;
    private final List<NetworkEvent> differenceAEvents;
    private final MemDataSource differenceA;
    private final MemDataSource differenceB;
    private boolean differenceAApplied;

    /**
     * Writes the network to the CGMES file and reads it twice, as the sender and as the receiver of the differences.
     */
    public CgmesEqDifference(Network network, Properties properties, Path cgmesFile) {
        network.write("CGMES", properties, cgmesFile);
        sender = Network.read(cgmesFile);
        receiver = Network.read(cgmesFile);
        baseId = sender.getExtension(CgmesMetadataModels.class)
            .getModelForSubset(CgmesSubset.EQUIPMENT).orElseThrow().getId();
        differenceAId = "urn:uuid:" + UUID.randomUUID();
        List<Line> lines = sender.getLineStream().toList();
        List<Line> changedLines = lines.subList(0, changedCount(lines.size()));
        Map<Line, double[]> impedancesBefore = changedLines.stream()
            .collect(Collectors.toMap(line -> line, line -> new double[] {line.getR(), line.getX()}));

        // Each difference is written just after its change, because the export reads the new values from the sender
        differenceAEvents = recordChange(() -> change(changedLines));
        differenceA = toDataSource(differenceAEvents, differenceAId, baseId);
        differenceB = toDataSource(recordChange(() -> impedancesBefore.forEach((line, rx) -> line.setR(rx[0]).setX(rx[1]))),
            baseId, differenceAId);

        // The sender gets the values of A again, because write exports A
        change(changedLines);
    }

    /**
     * Updates the receiver with A, or with B if the receiver has A.
     */
    public Network update() {
        receiver.update(differenceAApplied ? differenceB : differenceA);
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

    /**
     * Changes the sender and returns the recorded events, which are the input of the difference export.
     */
    private List<NetworkEvent> recordChange(Runnable change) {
        NetworkEventRecorder recorder = new NetworkEventRecorder();
        sender.addListener(recorder);
        change.run();
        sender.removeListener(recorder);
        return List.copyOf(recorder.getEvents());
    }

    private static void change(List<Line> lines) {
        lines.forEach(line -> line.setR(line.getR() + 1.0).setX(line.getX() + 1.0));
    }

    private static int changedCount(int size) {
        return (int) Math.round(size * CHANGED_FRACTION);
    }

    private MemDataSource toDataSource(List<NetworkEvent> events, String id, String supersedes) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        write(events, id, supersedes, os);
        MemDataSource dataSource = new MemDataSource();
        dataSource.putData(DIFFERENCE_FILE, os.toByteArray());
        return dataSource;
    }

    private void write(List<NetworkEvent> events, String id, String supersedes, OutputStream os) {
        CgmesExportContext context = new CgmesExportContext(sender).setEqDifferenceEvents(events, UnsupportedChangeBehavior.FAIL);
        CgmesMetadataModel header = CgmesExport.initializeModelForExport(sender, CgmesSubset.EQUIPMENT, context, true, true);
        header.setId(id);
        header.clearSupersedes();
        header.addSupersedes(supersedes);
        try {
            XMLStreamWriter writer = XmlUtil.initializeWriter(true, "    ", os);
            EquipmentExport.write(sender, writer, context, header);
            writer.close();
        } catch (XMLStreamException e) {
            throw new UncheckedXmlStreamException(e);
        }
    }
}
