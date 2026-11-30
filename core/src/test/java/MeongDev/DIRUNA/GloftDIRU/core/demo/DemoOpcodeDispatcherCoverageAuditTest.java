package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import static org.junit.Assert.*;

public final class DemoOpcodeDispatcherCoverageAuditTest {
    private static Set<Integer> set(Integer... values) {
        return new LinkedHashSet<Integer>(Arrays.asList(values));
    }

    @Test public void recordsCurrentDescriptorCoverageWithoutClaimingFullRuntimeSupport() {
        assertEquals(set(1,2,4,5,6,8,9,10,11,13,14,15,16,17,18,25,26,27),
                DemoOpcodeOperandDescriptor.all().keySet());
    }

    @Test public void recordsDispatchPlanCoverageSeparatelyFromOperandCoverage() {
        Set<Integer> supportedPlans = new LinkedHashSet<Integer>();
        for (int opcode = 1; opcode <= 27; opcode++) {
            try {
                DemoOpcodeDispatchPlan.forOpcode(opcode, false);
                supportedPlans.add(opcode);
            } catch (IllegalArgumentException unsupported) {
                // Explicitly unsupported plans remain outside the set.
            }
        }
        assertEquals(set(1,2,4,5,6,7,8,9,10,11,13,14,15,16,17,18,25,26,27),
                supportedPlans);
    }

    @Test public void dryRunRegistryIsOnlyTheIntersectionOfDescriptorAndPlanCoverage() {
        DemoOpcodeHandlerRegistry registry = DemoOpcodeHandlerRegistry.dryRunRegistry();
        Set<Integer> expected = set(1,2,4,5,6,8,9,10,11,13,14,15,16,17,18,25,26,27);
        assertEquals(expected, registry.handlers().keySet());
        for (int opcode = 1; opcode <= 27; opcode++) {
            assertEquals(expected.contains(opcode), registry.supports(opcode));
        }
    }

    @Test public void opcodesWithPlansButNoOperandDescriptorRemainUnregistered() {
        DemoOpcodeHandlerRegistry registry = DemoOpcodeHandlerRegistry.dryRunRegistry();
        assertTrue(DemoOpcodeDispatchPlan.forOpcode(7, false) != null);
        assertTrue(DemoOpcodeDispatchPlan.forOpcode(10, false) != null);
        assertTrue(DemoOpcodeDispatchPlan.forOpcode(14, false) != null);
        assertTrue(DemoOpcodeDispatchPlan.forOpcode(15, false) != null);
        assertFalse(registry.supports(7));
        assertTrue(registry.supports(10));
        assertTrue(registry.supports(14));
        assertTrue(registry.supports(15));
    }

    @Test public void unsupportedOpcodeFamiliesStayExplicitlyOutsideDispatch() {
        for (int opcode : new int[]{3,19,20,21,22,23,24}) {
            try {
                DemoOpcodeDispatchPlan.forOpcode(opcode, false);
                fail("opcode " + opcode + " has no verified runtime contract");
            } catch (IllegalArgumentException expected) {
                assertTrue(expected.getMessage().contains("no verified"));
            }
        }
    }
}
