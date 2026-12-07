package com.nexaries.nexaris.security;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class SecurityManagerTest {
    @Test void readOnlyOperationDoesNotAskForConfirmation() {
        var records = new ArrayList<AuditRecord>();
        var manager = new SecurityManager(request -> fail("No debe pedir confirmación"), records::add);
        var decision = manager.evaluate(OperationRequest.create("search", ProtectedOperation.READ, "Buscar", "workspace"));
        assertTrue(decision.approved());
        assertEquals(1, records.size());
    }
    @Test void destructiveOperationRequiresExplicitApproval() {
        var records = new ArrayList<AuditRecord>();
        var manager = new SecurityManager(request -> false, records::add);
        var decision = manager.evaluate(OperationRequest.create("file.manager", ProtectedOperation.DELETE, "Eliminar archivo", "a.txt"));
        assertFalse(decision.approved());
        assertFalse(records.get(0).approved());
    }
}
