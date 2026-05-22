import java.time.LocalDate;

public class Berles {
    private final int uid;
    private final int chefid;
    private final LocalDate startdate;
    private final LocalDate enddate;
    private final double daily_rate;
    private final String name;
    private final String cuisine;

    public Berles(int uid, int chefid, LocalDate startdate, LocalDate enddate, double daily_rate, String name, String cuisine) {
        this.uid = uid;
        this.chefid = chefid;
        this.startdate = startdate;
        this.enddate = enddate;
        this.daily_rate = daily_rate;
        this.name = name;
        this.cuisine = cuisine;
    }

    public int getUid() {
        return uid;
    }

    public int getChefid() {
        return chefid;
    }

    public LocalDate getStartdate() {
        return startdate;
    }

    public LocalDate getEnddate() {
        return enddate;
    }

    public double getDailyRate() {
        return daily_rate;
    }

    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }



    public double getTotalPrice() {
        return getDurationDays() * daily_rate;
    }


    public long getDurationDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(startdate, enddate) + 1;
    }

    public boolean overlapsInclusive(LocalDate fromInclusive, LocalDate toInclusive) {
        return !(enddate.isBefore(fromInclusive) || startdate.isAfter(toInclusive));
    }



    public long getOverlapDaysInclusive(LocalDate fromInclusive, LocalDate toInclusive) {
        LocalDate overlapStart = startdate.isAfter(fromInclusive) ? startdate : fromInclusive;
        LocalDate overlapEnd = enddate.isBefore(toInclusive) ? enddate : toInclusive;
        return java.time.temporal.ChronoUnit.DAYS.between(overlapStart, overlapEnd) + 1;
    }
}

