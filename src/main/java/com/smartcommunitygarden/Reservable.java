
package com.smartcommunitygarden;

import java.time.LocalDate;

public interface Reservable {

    boolean canReserve(LocalDate startDate, LocalDate endDate);

    void reserve(LocalDate startDate, LocalDate endDate);

    void cancelReservation();
}
