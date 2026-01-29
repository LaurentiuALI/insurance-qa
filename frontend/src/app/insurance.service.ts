import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface InsuranceRequest {
  id?: string;
  firstName: string;
  lastName: string;
  age: number;
  insuranceType: string;
  coverageAmount: number;
  calculatedPremium?: number;
}

@Injectable({
  providedIn: 'root'
})
export class InsuranceService {
  // NOTE: For local development, point directly to the backend. 
  // For Docker/Production (served via Nginx), change this to '/api/insurance' to use the relative proxy.
  private apiUrl = 'http://localhost:8080/api/insurance';

  constructor(private http: HttpClient) { }

  calculatePremium(request: InsuranceRequest): Observable<InsuranceRequest> {
    return this.http.post<InsuranceRequest>(`${this.apiUrl}/calculate`, request);
  }

  finalizeAndDownload(request: InsuranceRequest): Observable<Blob> {
    return this.http.post(`${this.apiUrl}/finalize`, request, { responseType: 'blob' });
  }
}
