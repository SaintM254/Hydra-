package com.hydraplus.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class LocationFixRulesTest {
    @Test public void recentFixesOnly(){assertTrue(LocationFixRules.fresh(1000000,990000,120000));assertFalse(LocationFixRules.fresh(1000000,800000,120000));assertFalse(LocationFixRules.fresh(1000000,0,120000));assertFalse(LocationFixRules.fresh(1000000,1100000,120000));}
    @Test public void coordinatesAndPermission(){assertTrue(LocationFixRules.valid(-0.3,36.1));assertFalse(LocationFixRules.valid(91,0));assertFalse(LocationFixRules.valid(Double.NaN,0));assertTrue(LocationFixRules.allowed("network",false));assertFalse(LocationFixRules.allowed("gps",false));assertTrue(LocationFixRules.allowed("gps",true));}
}
