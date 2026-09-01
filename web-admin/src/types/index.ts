export interface ProjectResponse {
  id: number;
  name: string;
  description?: string;
  location?: string;
  status: string;
}

export interface PhaseResponse {
  id: number;
  projectId: number;
  name: string;
  status: string;
}

export interface BuildingResponse {
  id: number;
  phaseId: number;
  name: string;
  status: string;
}

export interface UnitResponse {
  id: number;
  buildingId: number;
  unitNumber: string;
  unitType?: string;
  area?: number;
  floor?: number;
  price: number;
  status: "AVAILABLE" | "RESERVED" | "SOLD" | "BLOCKED";
}

export interface CustomerResponse {
  id: number;
  customerNumber: string;
  name: string;
  email?: string;
  phone?: string;
  status: string;
}

export interface ReservationResponse {
  id: number;
  customerId: number;
  unitId: number;
  brokerId?: number;
  reservationDate: string;
  reservationAmount: number;
  status: string;
}

export interface InstallmentResponse {
  id: number;
  contractId: number;
  installmentNumber: number;
  dueDate: string;
  amount: number;
  paidAmount: number;
  status: "UNPAID" | "PARTIALLY_PAID" | "PAID";
}

export interface ContractResponse {
  id: number;
  contractNumber: string;
  reservationId: number;
  contractDate: string;
  totalAmount: number;
  downPayment: number;
  status: string;
  installments: InstallmentResponse[];
}

export interface PaymentResponse {
  id: number;
  installmentId: number;
  paymentDate: string;
  amount: number;
  paymentMethod: string;
  referenceNumber?: string;
}
