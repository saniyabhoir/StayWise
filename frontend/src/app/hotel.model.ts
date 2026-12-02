export interface Hotel {
  id: number;
  name: string;
  location: string;
  description: string;
  amenities: string[];
  pricePerNight: number;
  roomType: string;
  totalRooms: number;
  cancellationPolicy: string;
}

export interface Booking {
  reference: string;
  hotelName: string;
  location: string;
  checkIn: string;
  checkOut: string;
  guestName: string;
  guestEmail: string;
  nights: number;
  pricePerNight: number;
  totalPrice: number;
  cancellationPolicy: string;
  status: 'CONFIRMED' | 'CANCELLED';
}
