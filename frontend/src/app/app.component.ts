
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Booking, Hotel } from './hotel.model';
import { StaywiseApiService } from './staywise-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html'
})
export class AppComponent implements OnInit {

  hotels: Hotel[] = [];
  selectedHotel: Hotel | null = null;

  location = '';
  sortBy = 'recommended';

  checkIn = '';
  checkOut = '';

  guestName = '';
  guestEmail = '';

  booking: Booking | null = null;
  lookupReference = '';
  lookupEmail = '';
  lookupResult: Booking | null = null;

  message = '';
  error = '';

  loading = false;
  checkingAvailability = false;
  submittingBooking = false;
  lookingUpBooking = false;

  availableRooms: number | null = null;

  today = this.getToday();

  constructor(private api: StaywiseApiService) {}

  ngOnInit(): void {
    this.loadHotels();
  }

  private getToday(): string {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  get hotelCount(): number {
    return this.hotels.length;
  }

  get displayedHotels(): Hotel[] {
    const result = [...this.hotels];

    switch (this.sortBy) {
      case 'priceLow':
        return result.sort((a, b) => a.pricePerNight - b.pricePerNight);

      case 'priceHigh':
        return result.sort((a, b) => b.pricePerNight - a.pricePerNight);

      case 'name':
        return result.sort((a, b) => a.name.localeCompare(b.name));

      default:
        return result;
    }
  }

  hotelImage(hotel: Hotel): string {
    const images: Record<number, string> = {
      1: 'assets/hotels/mumbai.jpg',
      2: 'assets/hotels/goa.jpg',
      3: 'assets/hotels/pune.jpg',
      4: 'assets/hotels/udaipur.jpg',
      5: 'assets/hotels/bangalore.jpg'
    };

    return images[hotel.id] || 'assets/hotels/hotel-placeholder.svg';
  }

  onImageError(event: Event): void {
    const image = event.target as HTMLImageElement;

    if (!image.src.endsWith('hotel-placeholder.svg')) {
      image.src = 'assets/hotels/hotel-placeholder.svg';
    }
  }

  loadHotels(): void {
    this.loading = true;
    this.error = '';
    this.message = '';

    this.api.hotels(this.location).subscribe({
      next: (data) => {
        this.hotels = data;
        this.loading = false;

        if (data.length === 0) {
          this.message = '';
        }
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.showError(err);
      }
    });
  }

  clearSearch(): void {
    this.location = '';
    this.loadHotels();
  }

  chooseHotel(hotel: Hotel): void {
    this.selectedHotel = hotel;

    this.checkIn = '';
    this.checkOut = '';
    this.guestName = '';
    this.guestEmail = '';

    this.booking = null;
    this.availableRooms = null;

    this.message = '';
    this.error = '';

    // Wait for Angular to render the booking section before scrolling.
    setTimeout(() => {
      document.getElementById('booking')?.scrollIntoView({
        behavior: 'smooth',
        block: 'start'
      });
    }, 100);
  }

  get nights(): number {
    if (!this.checkIn || !this.checkOut) {
      return 0;
    }

    const start = new Date(`${this.checkIn}T00:00:00`);
    const end = new Date(`${this.checkOut}T00:00:00`);

    const difference = end.getTime() - start.getTime();

    return difference > 0
      ? Math.round(difference / (1000 * 60 * 60 * 24))
      : 0;
  }

  get estimatedTotal(): number {
    if (!this.selectedHotel || this.nights <= 0) {
      return 0;
    }

    return this.selectedHotel.pricePerNight * this.nights;
  }

  checkAvailability(): void {
    if (!this.selectedHotel) {
      return;
    }

    this.error = '';
    this.message = '';
    this.availableRooms = null;

    if (!this.checkIn || !this.checkOut) {
      this.error = 'Please select both check-in and check-out dates.';
      return;
    }

    if (this.checkIn < this.today) {
      this.error = 'Check-in date cannot be in the past.';
      return;
    }

    if (this.nights <= 0) {
      this.error = 'Check-out date must be after check-in date.';
      return;
    }

    this.checkingAvailability = true;

    this.api.availability(
      this.selectedHotel.id,
      this.checkIn,
      this.checkOut
    ).subscribe({
      next: (response) => {
        this.availableRooms = response.availableRooms;
        this.checkingAvailability = false;

        this.message = response.availableRooms > 0
          ? 'Rooms are available for your selected dates.'
          : '';

        if (response.availableRooms === 0) {
          this.error = 'Sorry, no rooms are available for these dates.';
        }
      },
      error: (err: HttpErrorResponse) => {
        this.checkingAvailability = false;
        this.showError(err);
      }
    });
  }

  makeBooking(): void {
    if (!this.selectedHotel) {
      return;
    }

    this.error = '';
    this.message = '';

    if (!this.guestName.trim()) {
      this.error = 'Please enter the guest name.';
      return;
    }

    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailPattern.test(this.guestEmail.trim())) {
      this.error = 'Please enter a valid email address.';
      return;
    }

    if (this.nights <= 0) {
      this.error = 'Please select valid check-in and check-out dates.';
      return;
    }

    if (this.availableRooms === null) {
      this.error = 'Please check room availability before booking.';
      return;
    }

    if (this.availableRooms === 0) {
      this.error = 'No rooms are available for your selected dates.';
      return;
    }

    this.submittingBooking = true;

    const payload = {
      hotelId: this.selectedHotel.id,
      checkIn: this.checkIn,
      checkOut: this.checkOut,
      guestName: this.guestName.trim(),
      guestEmail: this.guestEmail.trim()
    };

    this.api.createBooking(payload).subscribe({
      next: (response) => {
        this.booking = response;
        this.submittingBooking = false;
        this.message = 'Your reservation has been confirmed.';

        this.lookupReference = response.reference;
        this.lookupEmail = response.guestEmail;
      },
      error: (err: HttpErrorResponse) => {
        this.submittingBooking = false;
        this.showError(err);
      }
    });
  }

  lookup(): void {
    this.error = '';
    this.message = '';
    this.lookupResult = null;

    if (!this.lookupReference.trim() || !this.lookupEmail.trim()) {
      this.error = 'Please enter your booking reference and email address.';
      return;
    }

    this.lookingUpBooking = true;

    this.api.findBooking(
      this.lookupReference.trim(),
      this.lookupEmail.trim()
    ).subscribe({
      next: (response) => {
        this.lookupResult = response;
        this.lookingUpBooking = false;
        this.message = 'Booking details retrieved successfully.';
      },
      error: (err: HttpErrorResponse) => {
        this.lookingUpBooking = false;
        this.showError(err);
      }
    });
  }

  cancel(): void {
    if (!this.lookupResult) {
      return;
    }

    if (this.lookupResult.status === 'CANCELLED') {
      return;
    }

    const confirmed = window.confirm(
      'Are you sure you want to cancel this reservation?'
    );

    if (!confirmed) {
      return;
    }

    this.error = '';
    this.message = '';

    this.api.cancelBooking(
      this.lookupResult.reference,
      this.lookupEmail.trim()
    ).subscribe({
      next: (response) => {
        this.lookupResult = response;
        this.message = 'Your reservation has been cancelled.';
      },
      error: (err: HttpErrorResponse) => {
        this.showError(err);
      }
    });
  }

  private showError(err: HttpErrorResponse): void {
    console.error('StayWise API error:', err);

    if (err.error && typeof err.error === 'object' && err.error.message) {
      this.error = err.error.message;
    } else if (err.status === 0) {
      this.error = 'Unable to connect to the server. Please check whether the backend is running.';
    } else {
      this.error = 'Something went wrong. Please try again.';
    }
  }
}
