package com.example.hotelreservation.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class I18n {

    private static boolean greek = false;
    private static final Map<String, String[]> T = new HashMap<>();

    private I18n() {}

    public static boolean isGreek() { return greek; }
    public static void setGreek(boolean g) { greek = g; }

    private static void add(String key, String en, String el) { T.put(key, new String[]{en, el}); }

    public static String t(String key) {
        String[] v = T.get(key);
        if (v == null) return key;
        return greek ? v[1] : v[0];
    }

    public static String f(String key, Object... args) {
        return String.format(Locale.ROOT, t(key), args);
    }

    static {
        add("app.title", "Hotel Reservation System", "Σύστημα Κρατήσεων Ξενοδοχείου");
        add("hotel.name", "Hotel Name", "Όνομα Ξενοδοχείου");
        add("role.user", "Receptionist", "Ρεσεψιόν");
        add("role.admin", "Admin", "Διαχειριστής");
        add("logout", "Logout", "Αποσύνδεση");
        add("search", "Search", "Αναζήτηση");
        add("mode.Client", "Client", "Πελάτης");
        add("mode.Dates", "Dates", "Ημερομηνίες");
        add("mode.Room", "Room", "Δωμάτιο");
        add("prompt.Client", "Client name, e.g. Nikolaou", "Όνομα πελάτη, π.χ. Νικολάου");
        add("prompt.Dates", "Date, e.g. 15/12/2026", "Ημερομηνία, π.χ. 15/12/2026");
        add("prompt.Room", "Room number, e.g. 102", "Αριθμός δωματίου, π.χ. 102");
        add("status.Confirmed", "Confirmed", "Επιβεβαιωμένη");
        add("status.Pending", "Pending", "Σε αναμονή");
        add("status.Cancelled", "Cancelled", "Ακυρωμένη");
        add("service.None", "None", "Καμία");
        add("service.Breakfast", "Breakfast", "Πρωινό");
        add("service.Room service", "Room service", "Υπηρεσία δωματίου");
        add("service.Airport transfer", "Airport transfer", "Μεταφορά αεροδρομίου");
        add("fac.Wi-Fi", "Wi-Fi", "Wi-Fi");
        add("fac.AC", "AC", "Κλιματισμός");
        add("fac.Room service", "Room service", "Υπηρεσία δωματίου");
        add("fac.Sea view", "Sea view", "Θέα θάλασσα");
        add("fac.Parking", "Parking", "Πάρκινγκ");
        add("fac.Breakfast", "Breakfast", "Πρωινό");
        add("type.Single", "Single", "Μονόκλινο");
        add("type.Double", "Double", "Δίκλινο");
        add("type.Twin", "Twin", "Twin");
        add("type.Family", "Family", "Οικογενειακό");
        add("type.Suite", "Suite", "Σουίτα");
        add("type.Deluxe", "Deluxe", "Deluxe");

        add("login.subtitle", "Sign in to continue", "Συνδεθείτε για να συνεχίσετε");
        add("login.signinas", "Sign in as", "Σύνδεση ως");
        add("login.user", "User", "Χρήστης");
        add("login.admin", "Admin", "Διαχειριστής");
        add("login.user.sub", "Receptionist", "Ρεσεψιόν");
        add("login.admin.sub", "Owner / Manager", "Ιδιοκτήτης / Διευθυντής");
        add("login.username", "Username", "Όνομα χρήστη");
        add("login.password", "Password", "Κωδικός");
        add("login.username.prompt", "Enter username", "Εισάγετε όνομα χρήστη");
        add("login.password.prompt", "Enter password", "Εισάγετε κωδικό");
        add("login.button", "Login", "Σύνδεση");
        add("login.empty", "Please enter both username and password.", "Συμπληρώστε όνομα χρήστη και κωδικό.");
        add("login.wrong", "Wrong username or password for the selected role.", "Λάθος όνομα χρήστη ή κωδικός για τον επιλεγμένο ρόλο.");
        add("login.hint", "Demo accounts: user / 1234  ·  admin / 1234", "Δοκιμαστικοί λογαριασμοί: user / 1234  ·  admin / 1234");

        add("dash.title", "Room Dashboard", "Πίνακας Δωματίων");
        add("dash.available", "Available", "Διαθέσιμο");
        add("dash.occupied", "Occupied", "Κατειλημμένο");
        add("dash.room", "Room %s", "Δωμάτιο %s");
        add("dash.night", "%s / night", "%s / βράδυ");
        add("dash.reserve", "Reserve", "Κράτηση");
        add("dash.markOccupied", "Mark occupied", "Σήμανση ως κατειλημμένο");
        add("dash.markAvailable", "Mark available", "Σήμανση ως διαθέσιμο");
        add("search.back", "← Back to dashboard", "← Επιστροφή στον πίνακα");

        add("form.back", "← Back to dashboard", "← Πίσω στον πίνακα");
        add("form.title", "New reservation", "Νέα κράτηση");
        add("form.selected", "Selected: Room %s · %s · %s / night", "Επιλεγμένο: Δωμάτιο %s · %s · %s / βράδυ");
        add("form.first", "First name", "Όνομα");
        add("form.last", "Last name", "Επώνυμο");
        add("form.phone", "Phone", "Τηλέφωνο");
        add("form.email", "Email", "Email");
        add("form.checkin", "Check-in", "Άφιξη");
        add("form.checkout", "Check-out", "Αναχώρηση");
        add("form.guests", "Guests", "Επισκέπτες");
        add("form.services", "Extra services", "Επιπλέον υπηρεσίες");
        add("form.requests", "Special requests", "Ειδικά αιτήματα");
        add("form.optional", "Optional", "Προαιρετικό");
        add("form.selectdate", "Select date", "Επιλέξτε ημερομηνία");
        add("form.cancel", "Cancel", "Άκυρο");
        add("form.confirm", "Confirm reservation", "Επιβεβαίωση κράτησης");
        add("form.eg.first", "e.g. Nikos", "π.χ. Νίκος");
        add("form.eg.last", "e.g. Nikolaou", "π.χ. Νικολάου");
        add("sum.title", "Price summary", "Σύνοψη τιμής");
        add("sum.nights", "Nights", "Διανυκτερεύσεις");
        add("sum.rate", "Rate per night", "Τιμή ανά βράδυ");
        add("sum.services", "Services", "Υπηρεσίες");
        add("sum.total", "Total", "Σύνολο");
        add("form.unavailable", "Room %s is not available for these dates.", "Το δωμάτιο %s δεν είναι διαθέσιμο για αυτές τις ημερομηνίες.");
        add("done.title", "Reservation confirmed!", "Η κράτηση ολοκληρώθηκε!");
        add("done.window", "Reservation confirmed", "Επιβεβαίωση κράτησης");
        add("done.body", "Booking no. %s · Room %s\n%s → %s (%d nights)\nTotal: %s",
                "Κράτηση αρ. %s · Δωμάτιο %s\n%s → %s (%d βράδια)\nΣύνολο: %s");

        add("search.title", "Search results", "Αποτελέσματα αναζήτησης");
        add("search.summary", "Search by: %s · %s · %d results", "Αναζήτηση: %s · %s · %d αποτελέσματα");
        add("search.all", "all reservations", "όλες οι κρατήσεις");
        add("search.baddate", "Please type the date as dd/MM/yyyy, e.g. 15/12/2026.", "Γράψτε την ημερομηνία ως ηη/μμ/εεεε, π.χ. 15/12/2026.");
        add("search.none", "No reservations found.", "Δεν βρέθηκαν κρατήσεις.");
        add("search.prompt", "Client name, room number, date (15/12/2026) or booking no. (R-1005)",
                "Όνομα πελάτη, αριθμός δωματίου, ημερομηνία (15/12/2026) ή αρ. κράτησης (R-1005)");
        add("search.empty", "Type something to search for.", "Πληκτρολογήστε κάτι για αναζήτηση.");
        add("search.badroom", "Room numbers have 2–4 digits, e.g. 102.", "Οι αριθμοί δωματίων έχουν 2–4 ψηφία, π.χ. 102.");
        add("search.noroom", "There is no room %s in the hotel.", "Δεν υπάρχει δωμάτιο %s στο ξενοδοχείο.");
        add("search.badquery", "Type a client name, a room number, a date like 15/12/2026 or a booking no. like R-1005.",
                "Γράψτε όνομα πελάτη, αριθμό δωματίου, ημερομηνία όπως 15/12/2026 ή αρ. κράτησης όπως R-1005.");
        add("search.short", "Type at least 2 letters of the client's name.", "Γράψτε τουλάχιστον 2 γράμματα του ονόματος.");
        add("search.room.none", "Room %s has no reservations.", "Το δωμάτιο %s δεν έχει κρατήσεις.");
        add("search.room.cap", "up to %d guests", "έως %d άτομα");
        add("search.room.bookings", "Active reservations: %d", "Ενεργές κρατήσεις: %d");
        add("search.room.book", "Book this room", "Κράτηση δωματίου");
        add("dash.reserve.from", "Reserve from %s", "Κράτηση από %s");
        add("dash.stay.guest", "Guest: %s (%s)", "Πελάτης: %s (%s)");
        add("dash.stay.in", "Check-in: %s", "Άφιξη: %s");
        add("dash.stay.out", "Check-out: %s", "Αναχώρηση: %s");
        add("dash.stay.out.today", "Check-out: %s (today)", "Αναχώρηση: %s (σήμερα)");
        add("dash.stay.unknown", "Marked occupied by hand – no booked dates on record for this room.",
                "Σημειώθηκε ως κατειλημμένο χειροκίνητα – δεν υπάρχουν κρατημένες ημερομηνίες για το δωμάτιο.");
        add("dash.stay.booked", "Booked dates:", "Κρατημένες ημερομηνίες:");
        add("dash.stay.more", "+ %d more (see Reservations)", "+ %d ακόμη (δείτε Κρατήσεις)");
        add("dash.stay.free", "Free from: %s", "Ελεύθερο από: %s");
        add("form.calendar.hint", "Days in red are already booked for this room and cannot be chosen.",
                "Οι μέρες με κόκκινο είναι ήδη κρατημένες για αυτό το δωμάτιο και δεν επιλέγονται.");
        add("form.occupied.today.free", "Room %s is occupied today, so check-in cannot be today. First free check-in: %s.",
                "Το δωμάτιο %s είναι κατειλημμένο σήμερα, η άφιξη δεν μπορεί να είναι σήμερα. Πρώτη ελεύθερη άφιξη: %s.");
        add("form.in.booked", "Room %s is already booked on the night of %s. Choose another check-in date.",
                "Το δωμάτιο %s είναι ήδη κρατημένο τη νύχτα της %s. Επιλέξτε άλλη ημερομηνία άφιξης.");
        add("form.back.search", "← Back to search results", "← Πίσω στα αποτελέσματα");
        add("mode.Id", "Booking no.", "Αρ. κράτησης");
        add("col.id", "ID", "Κωδ.");
        add("col.client", "Client", "Πελάτης");
        add("col.room", "Room", "Δωμάτιο");
        add("col.in", "Check-in", "Άφιξη");
        add("col.out", "Check-out", "Αναχώρηση");
        add("col.status", "Status", "Κατάσταση");
        add("det.title", "Reservation details", "Λεπτομέρειες κράτησης");
        add("det.name", "Name", "Όνομα");
        add("det.phone", "Phone", "Τηλέφωνο");
        add("det.email", "Email", "Email");
        add("det.booking", "Booking no.", "Αρ. κράτησης");
        add("det.room", "Room", "Δωμάτιο");
        add("det.in", "Check-in", "Άφιξη");
        add("det.out", "Check-out", "Αναχώρηση");
        add("det.guests", "Guests", "Επισκέπτες");
        add("det.services", "Services", "Υπηρεσίες");
        add("det.status", "Status", "Κατάσταση");
        add("det.total", "Total", "Σύνολο");
        add("det.cancel", "Cancel reservation", "Ακύρωση κράτησης");
        add("det.cancel.q", "Cancel reservation %s for %s?", "Ακύρωση της κράτησης %s για %s;");
        add("det.cancel.done", "Reservation %s was cancelled.", "Η κράτηση %s ακυρώθηκε.");
        add("det.done", "Done", "Ολοκληρώθηκε");
        add("yes", "Yes", "Ναι");
        add("no", "No", "Όχι");

        add("admin.title", "Admin panel", "Πίνακας διαχείρισης");
        add("admin.rooms", "Rooms", "Δωμάτια");
        add("admin.col.number", "Room", "Δωμάτιο");
        add("admin.col.type", "Type", "Τύπος");
        add("admin.col.price", "Price / night", "Τιμή / βράδυ");
        add("admin.col.cap", "Guests", "Άτομα");
        add("admin.col.fac", "Facilities", "Παροχές");
        add("admin.edit", "Edit room", "Επεξεργασία δωματίου");
        add("admin.add", "Add room", "Προσθήκη δωματίου");
        add("admin.new", "+ New room", "+ Νέο δωμάτιο");
        add("admin.number", "Room number", "Αριθμός δωματίου");
        add("admin.type", "Room type", "Τύπος δωματίου");
        add("admin.price", "Price per night (€)", "Τιμή ανά βράδυ (€)");
        add("admin.cap", "Capacity (guests)", "Χωρητικότητα (άτομα)");
        add("admin.facilities", "Facilities", "Παροχές");
        add("admin.save", "Save", "Αποθήκευση");
        add("admin.delete", "Delete room", "Διαγραφή δωματίου");
        add("admin.err.number", "Room number must be 2–4 digits.", "Ο αριθμός δωματίου πρέπει να έχει 2–4 ψηφία.");
        add("admin.err.dup", "Room %s already exists.", "Το δωμάτιο %s υπάρχει ήδη.");
        add("admin.err.price", "Enter a price greater than 0, e.g. 85.", "Εισάγετε τιμή μεγαλύτερη από 0, π.χ. 85.");
        add("admin.err.cap", "Capacity must be a whole number from 1 to 6.", "Η χωρητικότητα πρέπει να είναι ακέραιος 1 έως 6.");
        add("admin.saved", "Room %s was saved.", "Το δωμάτιο %s αποθηκεύτηκε.");
        add("admin.added", "Room %s was added.", "Το δωμάτιο %s προστέθηκε.");
        add("admin.delete.q", "Delete room %s? This cannot be undone.", "Διαγραφή του δωματίου %s; Η ενέργεια δεν αναιρείται.");
        add("admin.deleted", "Room %s was deleted.", "Το δωμάτιο %s διαγράφηκε.");
        add("admin.delete.blocked", "Room %s has active reservations and cannot be deleted.", "Το δωμάτιο %s έχει ενεργές κρατήσεις και δεν μπορεί να διαγραφεί.");
        add("admin.services", "Hotel services", "Υπηρεσίες ξενοδοχείου");
        add("admin.svc.name", "Service name", "Όνομα υπηρεσίας");
        add("admin.svc.price", "Price (€)", "Τιμή (€)");
        add("admin.svc.add", "Save", "Αποθήκευση");
        add("admin.svc.remove", "Remove", "Αφαίρεση");
        add("admin.svc.err.name", "Enter a service name (2–30 characters).", "Εισάγετε όνομα υπηρεσίας (2–30 χαρακτήρες).");
        add("admin.svc.err.price", "Enter a price of 0 or more.", "Εισάγετε τιμή 0 ή μεγαλύτερη.");
        add("admin.svc.saved", "Service \"%s\" saved.", "Η υπηρεσία «%s» αποθηκεύτηκε.");
        add("admin.svc.removed", "Service \"%s\" removed.", "Η υπηρεσία «%s» αφαιρέθηκε.");
        add("info", "Information", "Πληροφορία");
        add("confirm", "Confirmation", "Επιβεβαίωση");

        add("v.required", "%s is required.", "Το πεδίο «%s» είναι υποχρεωτικό.");
        add("v.name", "%s must contain letters only (2–40 characters).", "Το πεδίο «%s» πρέπει να έχει μόνο γράμματα (2–40 χαρακτήρες).");
        add("v.phone", "Enter a valid phone number, e.g. +30 690 000 0000.", "Εισάγετε έγκυρο τηλέφωνο, π.χ. +30 690 000 0000.");
        add("v.email", "Invalid email format, e.g. name@example.com.", "Μη έγκυρο email, π.χ. name@example.com.");
        add("v.in.empty", "Select a check-in date.", "Επιλέξτε ημερομηνία άφιξης.");
        add("v.in.past", "Check-in cannot be in the past.", "Η άφιξη δεν μπορεί να είναι στο παρελθόν.");
        add("v.out.empty", "Select a check-out date.", "Επιλέξτε ημερομηνία αναχώρησης.");
        add("v.out.order", "Check-out must be after check-in.", "Η αναχώρηση πρέπει να είναι μετά την άφιξη.");
        add("v.out.long", "A stay can be at most %d nights.", "Η διαμονή μπορεί να είναι έως %d βράδια.");
        add("v.room.empty", "Select a room.", "Επιλέξτε δωμάτιο.");
        add("v.guests.empty", "Select the number of guests.", "Επιλέξτε αριθμό επισκεπτών.");
        add("v.guests.cap", "Room %s holds up to %d guests.", "Το δωμάτιο %s χωράει έως %d άτομα.");
        add("v.requests.long", "Special requests can be at most %d characters.", "Τα ειδικά αιτήματα μπορούν να έχουν έως %d χαρακτήρες.");

        add("res.button", "Reservations", "Κρατήσεις");
        add("res.title", "All reservations", "Όλες οι κρατήσεις");
        add("res.summary", "%d reservations · %d confirmed · %d pending · %d cancelled",
                "%d κρατήσεις · %d επιβεβαιωμένες · %d σε αναμονή · %d ακυρωμένες");
        add("res.filter.All", "All", "Όλες");
        add("res.make", "+ Make a reservation", "+ Νέα κράτηση");
        add("res.after", "Book this room after this stay", "Κράτηση του δωματίου μετά από αυτή τη διαμονή");
        add("res.select", "Select a reservation in the table to see all its details.",
                "Επιλέξτε μια κράτηση στον πίνακα για να δείτε όλες τις λεπτομέρειες.");
        add("res.none", "There are no reservations yet.", "Δεν υπάρχουν ακόμη κρατήσεις.");
        add("res.none.filter", "No reservations with status \"%s\".", "Δεν υπάρχουν κρατήσεις με κατάσταση «%s».");
        add("res.err.roomgone", "Room %s no longer exists, so it cannot be booked again.",
                "Το δωμάτιο %s δεν υπάρχει πλέον και δεν μπορεί να κρατηθεί ξανά.");
        add("res.err.cancelled", "Reservation %s is cancelled. Use \"+ Make a reservation\" instead.",
                "Η κράτηση %s είναι ακυρωμένη. Χρησιμοποιήστε το «+ Νέα κράτηση».");
        add("res.err.already", "Reservation %s is already cancelled.", "Η κράτηση %s έχει ήδη ακυρωθεί.");
        add("res.err.past", "Reservation %s has already ended and cannot be cancelled.",
                "Η κράτηση %s έχει ήδη ολοκληρωθεί και δεν μπορεί να ακυρωθεί.");
        add("error", "Error", "Σφάλμα");
        add("col.phone", "Phone", "Τηλέφωνο");
        add("col.email", "Email", "Email");
        add("col.nights", "Nights", "Βράδια");
        add("col.guests", "Guests", "Άτομα");
        add("col.service", "Services", "Υπηρεσίες");
        add("col.total", "Total", "Σύνολο");
        add("det.nights", "Nights", "Βράδια");
        add("det.requests", "Special requests", "Ειδικά αιτήματα");

        add("form.room", "Room", "Δωμάτιο");
        add("form.room.prompt", "Choose a room", "Επιλέξτε δωμάτιο");
        add("form.room.option", "Room %s · %s · %s / night · up to %d guests",
                "Δωμάτιο %s · %s · %s / βράδυ · έως %d άτομα");
        add("form.room.none", "No rooms exist. Ask the admin to add one.",
                "Δεν υπάρχουν δωμάτια. Ζητήστε από τον διαχειριστή να προσθέσει.");
        add("form.noroom", "No room selected yet – choose one below.", "Δεν έχει επιλεγεί δωμάτιο – επιλέξτε παρακάτω.");
        add("form.after.hint", "Check-in set to %s, the first free day for room %s after the current stay.",
                "Η άφιξη ορίστηκε στις %s, την πρώτη ελεύθερη μέρα του δωματίου %s μετά την τρέχουσα διαμονή.");
        add("form.back.res", "← Back to reservations", "← Πίσω στις κρατήσεις");
        add("form.fix", "Please correct the fields marked in red.", "Διορθώστε τα πεδία που εμφανίζονται με κόκκινο.");
        add("form.conflict", "Room %s is already booked %s → %s (%s). First free check-in: %s.",
                "Το δωμάτιο %s είναι ήδη κρατημένο %s → %s (%s). Πρώτη ελεύθερη άφιξη: %s.");
        add("form.occupied.today", "Room %s is occupied right now. Choose a check-in from tomorrow or another room.",
                "Το δωμάτιο %s είναι κατειλημμένο τώρα. Επιλέξτε άφιξη από αύριο ή άλλο δωμάτιο.");
        add("form.room.gone", "This room was removed. Please choose another room.",
                "Το δωμάτιο αφαιρέθηκε. Επιλέξτε άλλο δωμάτιο.");
        add("form.status", "Reservation status", "Κατάσταση κράτησης");
        add("form.status.pending.hint", "The room is held for these dates. Confirm it later from Reservations.",
                "Το δωμάτιο δεσμεύεται για αυτές τις ημερομηνίες. Επιβεβαιώστε το αργότερα από τις Κρατήσεις.");
        add("v.status.empty", "Select a reservation status.", "Επιλέξτε κατάσταση κράτησης.");
        add("done.title.pending", "Reservation saved as pending", "Η κράτηση αποθηκεύτηκε σε αναμονή");
        add("det.confirm", "Confirm reservation", "Επιβεβαίωση κράτησης");
        add("det.confirm.q", "Confirm reservation %s for %s?", "Επιβεβαίωση της κράτησης %s για %s;");
        add("det.confirm.done", "Reservation %s is now confirmed.", "Η κράτηση %s επιβεβαιώθηκε.");
        add("det.confirm.already", "Reservation %s is already confirmed.", "Η κράτηση %s είναι ήδη επιβεβαιωμένη.");
        add("det.confirm.cancelled", "Reservation %s is cancelled and cannot be confirmed.",
                "Η κράτηση %s είναι ακυρωμένη και δεν μπορεί να επιβεβαιωθεί.");
        add("det.confirm.past", "Reservation %s has already ended and cannot be confirmed.",
                "Η κράτηση %s έχει ήδη ολοκληρωθεί και δεν μπορεί να επιβεβαιωθεί.");
        add("form.save.failed", "The reservation could not be saved: %s", "Η κράτηση δεν αποθηκεύτηκε: %s");
    }
}
