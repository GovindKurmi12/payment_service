export interface CreateUserRequest {
  userId: string;
  name: string;
  email: string;
  phone?: string;
}

export interface UserResponse {
  userId: string;
  name: string;
  email: string;
  phone?: string;
  status: string;
  createdAt: Date;
  updatedAt: Date;
}

