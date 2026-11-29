package org.example;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.time.LocalDate;

import static org.junit.Assert.*;

/**
 * Tests for the main features of the system.
 */
public class CampsiteManagerTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder(); // gives each test a throwaway folder

    private CampsiteManager manager;
    private Guest guest;
    private LocalDate start;
    private LocalDate end;

    /**
     * Before each test, set up one campsite with two areas:
     *   A1: P1 (bungalow, 4 beds, €100/night) and P2 (powered empty pitch, €20/night)
     *   A2: P3 (bungalow, 4 beds, €120/night)
     */
    @Before
    public void setUp() {
        manager = new CampsiteManager();
        manager.addCampsite(new Campsite("Sunny Fields", "1 Road", 4, "012345", "Pool, WiFi"));
        manager.addArea("Sunny Fields", new CampingArea("A1", "Area one"));
        manager.addArea("Sunny Fields", new CampingArea("A2", "Area two"));
        manager.addPlot("Sunny Fields", "A1", new Plot("P1", Plot.BUNGALOW, true, 2, 4, 50, "Air Conditioning", 100, ""));
        manager.addPlot("Sunny Fields", "A1", new Plot("P2", Plot.EMPTY_PITCH, true, 0, 0, 80, "", 20, ""));
        manager.addPlot("Sunny Fields", "A2", new Plot("P3", Plot.BUNGALOW, true, 2, 4, 60, "", 120, ""));

        guest = manager.addGuest("Test Guest", LocalDate.of(2000, 1, 1), "Addr", "123", "a@b.com", "");

        start = LocalDate.now().plusDays(10);
        end = start.plusDays(3); // 3 nights
    }

    /** Helper to book a bungalow in area A1. */
    private Booking bookBungalow(LocalDate s, LocalDate e) {
        return manager.makeBooking(guest.getGuestId(), "Sunny Fields", "A1", s, e,
                2, Plot.BUNGALOW, false, 0, 0, 1000);
    }

    // ---------- adding ----------

    @Test
    public void cannotAddTwoCampsitesWithTheSameName() {
        assertFalse(manager.addCampsite(new Campsite("sunny fields", "x", 3, "x", "")));
        assertEquals(1, manager.getCampsites().size());
    }

    @Test
    public void areaIdMustBeUniqueWithinACampsite() {
        assertFalse(manager.addArea("Sunny Fields", new CampingArea("A1", "duplicate")));

        // the same ID is fine in a different campsite
        manager.addCampsite(new Campsite("Other Site", "x", 3, "x", ""));
        assertTrue(manager.addArea("Other Site", new CampingArea("A1", "ok")));
    }

    @Test
    public void staticPlotsAlwaysHavePowerAndPitchesHaveNoBeds() {
        Plot home = new Plot("X", Plot.MOBILE_HOME, false, 2, 4, 40, "", 50, "");
        Plot pitch = new Plot("Y", Plot.EMPTY_PITCH, false, 3, 6, 40, "", 10, "");
        assertTrue(home.isPowered());
        assertEquals(0, pitch.getBeds());
        assertEquals(0, pitch.getBedrooms());
    }

    @Test
    public void guestsGetIncreasingIds() {
        Guest second = manager.addGuest("Second", null, "", "", "", "");
        assertEquals(guest.getGuestId() + 1, second.getGuestId());
    }

    // ---------- booking ----------

    @Test
    public void bookingIsAssignedToAMatchingPlot() {
        Booking b = bookBungalow(start, end);
        assertNotNull(b);
        assertEquals("P1", b.getPlotId());
        assertEquals(300, b.getTotalCost(), 0.001); // 3 nights x €100
        assertTrue(guest.getBookings().contains(b));
    }

    @Test
    public void overlappingBookingIsRejectedButBackToBackIsAllowed() {
        assertNotNull(bookBungalow(start, end));
        // A1 has only one bungalow, so an overlapping stay can't be booked
        assertNull(bookBungalow(start.plusDays(1), end.plusDays(1)));
        // but a stay starting on the check-out day is fine
        assertNotNull(bookBungalow(end, end.plusDays(2)));
    }

    @Test
    public void bookingOverBudgetOrTooManyGuestsFails() {
        // 3 nights at €100 = €300, so a €200 budget is too low
        assertNull(manager.makeBooking(guest.getGuestId(), "Sunny Fields", "A1", start, end,
                2, Plot.BUNGALOW, false, 0, 0, 200));
        // the bungalow only has 4 beds
        assertNull(manager.makeBooking(guest.getGuestId(), "Sunny Fields", "A1", start, end,
                6, Plot.BUNGALOW, false, 0, 0, 1000));
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookingWithEndBeforeStartThrows() {
        bookBungalow(end, start);
    }

    // ---------- cancelling ----------

    @Test
    public void cancelRemovesBookingFromPlotAndGuest() {
        Booking b = bookBungalow(start, end);
        assertTrue(manager.cancelBooking(b.getBookingId()));
        assertNull(manager.findBooking(b.getBookingId()));
        assertFalse(guest.getBookings().contains(b));
        // the plot is free again
        assertNotNull(bookBungalow(start, end));
    }

    @Test
    public void cannotCancelAPastBooking() {
        Booking past = bookBungalow(LocalDate.now().minusDays(10), LocalDate.now().minusDays(5));
        assertFalse(manager.cancelBooking(past.getBookingId()));
    }

    // ---------- removing a plot ----------

    @Test
    public void removingAPlotMovesItsBookingToAnotherArea() {
        Booking b = bookBungalow(start, end);
        String report = manager.removePlot("Sunny Fields", "A1", "P1");

        assertTrue(report.contains("1 booking(s) moved"));
        assertEquals("A2", b.getAreaId());
        assertEquals("P3", b.getPlotId());
        assertEquals(360, b.getTotalCost(), 0.001); // price updated to P3's rate
        assertNull(manager.findCampsite("Sunny Fields").findArea("A1").findPlot("P1"));
    }

    @Test
    public void removingAPlotCancelsBookingIfNowhereSuitable() {
        Booking b1 = bookBungalow(start, end);                        // goes to P1
        manager.makeBooking(guest.getGuestId(), "Sunny Fields", "A2", start, end,
                2, Plot.BUNGALOW, false, 0, 0, 1000);                 // fills P3
        String report = manager.removePlot("Sunny Fields", "A1", "P1");

        assertTrue(report.contains("1 booking(s) cancelled"));
        assertFalse(guest.getBookings().contains(b1));
    }

    // ---------- smart find ----------

    @Test
    public void smartFindPicksTheCheapestSuitablePlot() {
        SmartFindResult r = manager.smartFind(2, 1000, 3, start, 3, "pool", CampsiteManager.ANY_TYPE, false, 0);
        assertNotNull(r);
        assertEquals("P2", r.getPlot().getPlotId()); // the €20 pitch is cheapest
    }

    @Test
    public void smartFindChecksStarsAndFacilities() {
        assertNull(manager.smartFind(2, 1000, 5, start, 3, "", CampsiteManager.ANY_TYPE, false, 0));
        // only P1 has air conditioning
        SmartFindResult r = manager.smartFind(2, 1000, 1, start, 3, "Pool, air conditioning",
                CampsiteManager.ANY_TYPE, false, 0);
        assertEquals("P1", r.getPlot().getPlotId());
    }

    @Test
    public void smartFindMovesTheDatesIfNeeded() {
        bookBungalow(start, end); // P1 is now taken for those dates
        SmartFindResult r = manager.smartFind(2, 1000, 1, start, 3, "air conditioning",
                CampsiteManager.ANY_TYPE, false, 7);
        assertNotNull(r);
        assertEquals(end, r.getStartDate()); // first free day is when the other booking ends
    }

    @Test
    public void splitFacilitiesIgnoresSpacesAndEmptyParts() {
        MyLinkedList<String> list = manager.splitFacilities(" Pool , ,WiFi,");
        assertEquals(2, list.size());
        assertEquals("Pool", list.get(0));
        assertEquals("WiFi", list.get(1));
    }

    // ---------- reports ----------

    @Test
    public void pendingReportShowsBookingsAndTotals() {
        bookBungalow(start, end);
        String report = manager.getAllPendingBookingsReport();
        assertTrue(report.contains("P1"));
        assertTrue(report.contains("1 pending booking(s)"));
        assertTrue(report.contains("300.00"));
    }

    @Test
    public void guestRecordSplitsPendingAndPastBookings() {
        Booking past = bookBungalow(LocalDate.now().minusDays(10), LocalDate.now().minusDays(5));
        Booking future = bookBungalow(start, end);
        String record = manager.getGuestRecord(guest.getGuestId());

        int pastHeading = record.indexOf("Past bookings");
        assertTrue(record.indexOf("#" + future.getBookingId()) < pastHeading);
        assertTrue(record.indexOf("#" + past.getBookingId()) > pastHeading);
    }

    // ---------- reset, save and load ----------

    @Test
    public void resetClearsAllData() {
        bookBungalow(start, end);
        manager.reset();
        assertTrue(manager.getCampsites().isEmpty());
        assertTrue(manager.getGuests().isEmpty());
    }

    @Test
    public void saveAndLoadKeepsAllTheData() throws Exception {
        Booking b = bookBungalow(start, end);
        File file = tempFolder.newFile("test.xml");
        manager.save(file);

        CampsiteManager loaded = new CampsiteManager();
        loaded.load(file);

        assertEquals(1, loaded.getCampsites().size());
        assertEquals(1, loaded.getGuests().size());
        Booking loadedBooking = loaded.findBooking(b.getBookingId());
        assertNotNull(loadedBooking);
        assertEquals(start, loadedBooking.getStartDate());

        // cancelling after loading should also remove it from the guest
        // (this checks XStream kept the plot and guest pointing at the same booking object)
        assertTrue(loaded.cancelBooking(b.getBookingId()));
        assertTrue(loaded.findGuest(guest.getGuestId()).getBookings().isEmpty());

        // new IDs should carry on from where they were
        Guest next = loaded.addGuest("New", null, "", "", "", "");
        assertEquals(guest.getGuestId() + 1, next.getGuestId());
    }
}
