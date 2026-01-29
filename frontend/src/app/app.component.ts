import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InsuranceService, InsuranceRequest } from './insurance.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  model: InsuranceRequest = {
    firstName: '',
    lastName: '',
    age: 25,
    insuranceType: 'HEALTH',
    coverageAmount: 10000
  };

  calculatedRequest: InsuranceRequest | null = null;
  isLoading = false;

  constructor(private insuranceService: InsuranceService) {}

  calculate() {
    this.isLoading = true;
    this.insuranceService.calculatePremium(this.model).subscribe({
      next: (result: InsuranceRequest) => {
        this.calculatedRequest = result;
        this.isLoading = false;
      },
      error: (err: unknown) => {
        console.error(err);
        this.isLoading = false;
        alert('Error calculating premium. Is the backend running?');
      }
    });
  }

  finalize() {
    if (!this.calculatedRequest) return;
    
    this.insuranceService.finalizeAndDownload(this.calculatedRequest).subscribe({
      next: (blob: Blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `policy_${this.calculatedRequest?.id || 'new'}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err: unknown) => {
        console.error(err);
        alert('Error generating PDF.');
      }
    });
  }
}
