package dev.portfolio;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class JobLogicTest {@Test void sum(){assertEquals(55,JobLogic.execute("SUM",10));}@Test void square(){assertEquals(1000000000000L,JobLogic.execute("SQUARE",1000000));}@Test void invalid(){assertThrows(IllegalArgumentException.class,()->JobLogic.execute("SUM",-1));}@Test void retry(){assertEquals("QUEUED",JobLogic.failureState(2));assertEquals("FAILED",JobLogic.failureState(3));}}
