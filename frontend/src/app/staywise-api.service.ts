import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Booking, Hotel } from './hotel.model';

@Injectable({ providedIn: 'root' })
export class StaywiseApiService {
  private readonly baseUrl = 'http://localhost:8081/api';

  constructor(private http: HttpClient) {}

  hotels(location = ''): Observable<Hotel[]> {
    let params = new HttpParams();
    if (location.trim()) params = params.set('location', location.trim());
    return this.http.get<Hotel[]>(`${this.baseUrl}/hotels`, { params });
  }

  availability(hotelId: number, checkIn: string, checkOut: string) {
    const params = new HttpParams().set('checkIn', checkIn).set('checkOut', checkOut);
    return this.http.get<{ hotelId: number; checkIn: string; checkOut: string; availableRooms: number }>(
      `${this.baseUrl}/hotels/${hotelId}/availability`, { params });
  }

  createBooking(payload: {
    hotelId: number; checkIn: string; checkOut: string; guestName: string; guestEmail: string;
  }): Observable<Booking> {
    return this.http.post<Booking>(`${this.baseUrl}/bookings`, payload);
  }

  findBooking(reference: string, email: string): Observable<Booking> {
    return this.http.get<Booking>(`${this.baseUrl}/bookings/${encodeURIComponent(reference)}`, {
      params: new HttpParams().set('email', email)
    });
  }

  cancelBooking(reference: string, email: string): Observable<Booking> {
    return this.http.delete<Booking>(`${this.baseUrl}/bookings/${encodeURIComponent(reference)}`, {
      params: new HttpParams().set('email', email)
    });
  }
}
