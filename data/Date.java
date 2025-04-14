public class Date {
    private int day, month, year;

    public Date(int day, int month, int year) {
        assert(day > 0 && day <= 31);
        assert(month > 0 && month <= 12);
        // Year is not checked, as it can be negative (BC)
        this.day = day;
        this.month = month;
        this.year = year;
    }

    public int getDay() {
        return day;
    }

    public int getMonth() {
        return month;
    }
    
    // Returns the month as a string
    public String getStringMonth() {
        switch (month) {
            case 1: return "Jan";
            case 2: return "Feb";
            case 3: return "Mar";
            case 4: return "Apr";
            case 5: return "May";
            case 6: return "Jun";
            case 7: return "Jul";
            case 8: return "Aug";
            case 9: return "Sep";
            case 10: return "Oct";
            case 11: return "Nov";
            case 12: return "Dec";
            default: return "Invalid month";
        }
    }

    public int getYear() {
        return year;
    }

    // Format of the date is YYYY-MM-DD
    @Override
    public String toString() {
        return String.format("%04d-%02d-%02d", year, month, day);
    }

    // Checks if the year is a leap year
    // A year is a leap year if it is divisible by 4, but not divisible by 100, 
    // unless it is also divisible by 400
    public boolean IsLeapYear(int year) {
        if (year % 4 == 0) {
            if (year % 100 == 0) {
                return year % 400 == 0;
            }
            return true;
        }
        return false;
    }

    // Checks if dates are equal
    public boolean AreDatesEqual(Date date) {
        return this.day == date.getDay() && this.month == date.getMonth() && 
            this.year == date.getYear();
    }

    // Returns true if this object's date is earlier than the date given in the parameter
    public boolean IsEarlier(Date date) {
        if (this.year < date.getYear()) {
            return true;
        } else if (this.year == date.getYear()) {
            if (this.month < date.getMonth()) {
                return true;
            } else if (this.month == date.getMonth()) {
                return this.day < date.getDay();
            }
        }
        return false;
    }

    public int NumberDaysInYear(int year){
        if (IsLeapYear(year)){
            return 366;
        } else {
            return 365;
        }
    }

    // Returns the number of days in the month
    public int NumberDaysInMonth(int month){
        assert(month >= 1 && month <= 12);
        switch (month) {
            case 4: case 6: case 9: case 11: // April, June, September, November
                return 30;
            case 2: // February
                return IsLeapYear(year) ? 29 : 28;
            default: // Other months
                return 31; 
        }
    }

    // Returns the next date (tomorrow)
    public Date NextDate() {
        Date nextDate = new Date(day, month, year);
        if (day < NumberDaysInMonth(month)) {
            nextDate.day++;
        } else {
            nextDate.day = 1;
            if (month < 12) {
                nextDate.month++;
            } else {
                nextDate.month = 1;
                nextDate.year++;
            }
        }
        return nextDate;
    }

    // Returns the previous date (yesterday)
    public Date PreviousDate() { 
        Date previousDate = new Date(day, month, year);
        if (day > 1) {
            previousDate.day--;
        } else {
            if (month > 1) {
                previousDate.month--;
            } else {
                previousDate.month = 12;
                previousDate.year--;
            }
            previousDate.day = NumberDaysInMonth(previousDate.month);
        }
        return previousDate;
    }

    // Shifts the date by n days
    // If n is positive, it shifts the date forward
    // If n is negative, it shifts the date backward
    public Date ShiftDate(int n){
        Date newDate = new Date(day, month, year);
        if (n > 0){
            for (int i = 0; i < n; i++){
                newDate = newDate.NextDate();
            }
        } else {
            for (int i = 0; i < -n; i++){
                newDate = newDate.PreviousDate();
            }
        }
        return newDate;
    }

    // Returns the number of days between two dates (inclusive) as an absolute value
    public int NumberOfDaysBetween(Date date){
        Date curr = new Date(day, month, year);
        if (curr.IsEarlier(date) == false) {
            Date temp = curr;
            curr = date;
            date = temp;
        }
        // `curr` is earlier than `date`
        int days = 0;
        // Add days until the end of the year
        if (curr.getYear() != date.getYear()){
            while (curr.getDay() != 1 || curr.getMonth() != 1){
                days++;
                curr = curr.NextDate();
            }
        }
        // Add full years
        while (curr.getYear() != date.getYear()){
            days += NumberDaysInYear(curr.getYear());
            curr.year++;
        }
        // Add days until we reach the final date
        while (curr.IsEarlier(date)){
            curr = curr.NextDate();
            days++;
        }
        return days + 1; // +1 to include the the last date
    }

    public static void main(String[] args) {
        Date date = new Date(21, 7, 2005); // my birthday
        Date date2 = new Date(31, 12, 2019); // first cases of Covid19 confirmed in China
        Date date3 = new Date(30, 11, 2022); // launch of the first ChatGPT
        Date date4 = new Date(3, 4, 2000); // playstation 2 released in Japan
        Date date5 = new Date(14, 2, 1970); // The Beatles released "Let It Be"
        Date date6 = new Date(1, 1, 2000); // just a pretty date i guess

        System.out.println(date3);
        System.out.println("Day: " + date3.getDay());
        System.out.println("Month: " + date3.getStringMonth());
        System.out.println("Year: " + date3.getYear());

        System.out.println("Is 2020 a leap year? " + date.IsLeapYear(2020));
        System.out.println("Is 2021 a leap year? " + date.IsLeapYear(2021));
        System.out.println("Is 2000 a leap year? " + date.IsLeapYear(2000));
        System.out.println("Is 1900 a leap year? " + date.IsLeapYear(1900));     
        
        
        System.out.println("Are dates equal? " + date.AreDatesEqual(date2));
        System.out.println("Is date " + date + " earlier than " + date2 + "? " + date.IsEarlier(date2));
        System.out.println("Is date " + date4 + " earlier than " + date6 + "? " + date4.IsEarlier(date6));
        System.out.println("Is date " + date5 + " earlier than " + date6 + "? " + date5.IsEarlier(date6));

        System.out.println("Number of days in February in " + date.getYear() + ": " + date.NumberDaysInMonth(2));
        System.out.println("Number of days in February in " + date4.getYear() + ": " + date4.NumberDaysInMonth(2));

        System.out.println("Next date of " + date + ": " + date.NextDate());
        System.out.println("Next date of " + date2 + ": " + date2.NextDate());
    
        System.out.println("Previous date of " + date6 + ": " + date6.PreviousDate());
        System.out.println("Previous date of " + date5 + ": " + date5.PreviousDate());
    
        System.out.println("Shift date of " + date + " by 7208 days: " + date.ShiftDate(7208));
        System.out.println("Shift date of " + date4 + " by -376 days: " + date4.ShiftDate(-376));

        System.out.println("Days between " + date + " and " + date2 + ": " + date.NumberOfDaysBetween(date2));
        System.out.println("Days between " + date2 + " and " + date + ": " + date2.NumberOfDaysBetween(date));

        System.out.println("Days between " + date4 + " and " + date6 + ": " + date4.NumberOfDaysBetween(date6));
        System.out.println("Days between " + date5 + " and " + date5.NextDate() + ": " + date5.NumberOfDaysBetween(date5.NextDate()));
        System.out.println("Days between " + date5 + " and " + date5.PreviousDate() + ": " + date5.NumberOfDaysBetween(date5.PreviousDate()));
    }
}