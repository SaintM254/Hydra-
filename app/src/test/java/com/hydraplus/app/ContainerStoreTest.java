package com.hydraplus.app;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
public class ContainerStoreTest {
    @Test public void removalPreservesOrMovesDefault(){
        assertEquals(1,ContainerStore.afterRemoval(2,0,3));
        assertEquals(1,ContainerStore.afterRemoval(1,1,3));
        assertEquals(1,ContainerStore.afterRemoval(2,2,2));
        assertEquals(-1,ContainerStore.afterRemoval(0,0,0));
        assertEquals(-1,ContainerStore.afterRemoval(-1,0,2));
    }
}
