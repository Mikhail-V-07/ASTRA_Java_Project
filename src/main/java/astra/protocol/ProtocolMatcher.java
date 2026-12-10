// this class gets and Alert and the list of med protocols.
// and checks each according to the alert type, severity level and
//whether the Alert indicator is in the relevantIndicators list


package astra.protocol; // Our protocol package

import astra.model.Alert;
import astra.model.MedicalProtocol;
import java.util.ArrayList;
import java.util.List;

// Finds protocols that match an alert
public class ProtocolMatcher {

    // Searches for matching protocols
    public List<MedicalProtocol> findMatchingProtocols(
            Alert alert,
            List<MedicalProtocol> protocols) {

        List<MedicalProtocol> matches = new ArrayList<>();

        if (alert == null || protocols == null) {
            return matches;
        }

        for (MedicalProtocol protocol : protocols) {

            if (protocol == null) {
                continue;
            }

            boolean sameType =
                    alert.getType() == protocol.getRelatedAlertType();

            boolean enoughSeverity =
                    alert.getSeverity().isAtLeast(
                            protocol.getMinimumSeverity());

            boolean sameIndicator =
                    protocol.getRelevantIndicators()
                            .contains(alert.getMeasurementType());

            if (sameType && enoughSeverity && sameIndicator) {
                matches.add(protocol);
            }
        }

        return matches;
    }
}