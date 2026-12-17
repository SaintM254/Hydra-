package com.hydraplus.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class WeatherClientTest {
    @Test public void separatesCityFromCountryForOpenMeteo(){assertEquals("Nakuru",WeatherClient.primaryTerm("  Nakuru, Kenya  "));assertEquals("kenya",WeatherClient.regionTerm("  Nakuru, Kenya  "));assertEquals("New York",WeatherClient.primaryTerm("New York"));assertEquals("",WeatherClient.regionTerm("New York"));}
}
