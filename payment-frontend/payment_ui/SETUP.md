# PaymentHub - Banking Payment UI

A modern, professional Angular 18 banking application UI built with Angular Material for the Payment Service. This application provides a complete user interface for managing payments, transfers, account balances, and analytics.

## Features

### 🎯 Dashboard
- Quick overview of account metrics
- Recent transactions display
- Quick action buttons
- Payment summary statistics
- Success rate tracking

### 💳 Payment Management
- **Send Payment**: Transfer funds securely
- **Payment History**: Track all transactions with advanced filters
- **Transaction Search**: Filter by date, amount, and status
- **Refund Management**: Process full and partial refunds
- **Retry Failed Payments**: Automatic retry for failed transactions

### 🏦 Account Management
- **Check Balance**: Real-time balance inquiry
- **Transfer Money**: Transfer between accounts
- **Account Information**: View account details

### 📊 Analytics
- **Personal Analytics**: Individual transaction metrics
- **Global Analytics**: System-wide statistics
- **Success Metrics**: Track payment success rates
- **Transaction Breakdown**: Status-wise transaction distribution

### 👤 User Profile
- **Profile Management**: Edit user information
- **Security Settings**: Password changes and 2FA setup
- **Account Status**: Monitor account activity

## Technology Stack

- **Framework**: Angular 18 (Latest)
- **UI Library**: Angular Material 18
- **Styling**: SCSS
- **Forms**: Reactive Forms
- **HTTP**: HttpClient
- **State Management**: RxJS Observables

## Project Structure

```
payment_ui/
├── src/
│   ├── app/
│   │   ├── components/
│   │   │   ├── layout/
│   │   │   │   ├── navbar/
│   │   │   │   └── sidebar/
│   │   │   ├── dashboard/
│   │   │   ├── payments/
│   │   │   │   ├── send-payment/
│   │   │   │   └── payment-history/
│   │   │   ├── account/
│   │   │   │   ├── account-balance/
│   │   │   │   └── transfer-money/
│   │   │   ├── analytics/
│   │   │   │   └── analytics-dashboard/
│   │   │   └── users/
│   │   │       └── user-profile/
│   │   ├── services/
│   │   │   ├── payment.service.ts
│   │   │   ├── account.service.ts
│   │   │   ├── user.service.ts
│   │   │   └── auth.service.ts
│   │   ├── models/
│   │   │   ├── payment.model.ts
│   │   │   ├── account.model.ts
│   │   │   └── user.model.ts
│   │   ├── app.component.ts
│   │   ├── app.routes.ts
│   │   └── app.config.ts
│   └── styles.scss
└── package.json
```

## Installation

### Prerequisites
- Node.js 22.19.0 or later
- npm 11.6.0 or later
- Angular CLI 18

### Setup Steps

1. **Navigate to the project directory**:
```bash
cd payment_ui
```

2. **Install dependencies**:
```bash
npm install
```

3. **Update API Configuration**:
Edit `src/app/services/payment.service.ts` and update the `apiUrl`:
```typescript
private apiUrl = 'http://your-api-server:8080/api/v1/payments';
```

Similarly update in `account.service.ts` and `user.service.ts`.

## Running the Application

### Development Server

Start the development server:
```bash
npm start
```

Or use Angular CLI:
```bash
ng serve
```

Navigate to `http://localhost:4200/` in your browser.

### Building for Production

Build the project:
```bash
npm run build
```

Or use Angular CLI:
```bash
ng build --configuration production
```

The build artifacts will be stored in the `dist/` directory.

### Running Tests

Execute unit tests:
```bash
npm test
```

Or use Angular CLI:
```bash
ng test
```

## API Integration

This application integrates with the Payment Service backend API. The API endpoints are:

### Payment Endpoints
- `POST /api/v1/payments` - Create payment
- `GET /api/v1/payments/{transactionId}` - Get payment details
- `GET /api/v1/payments/user/{userId}` - Get user payments
- `PUT /api/v1/payments/{transactionId}/process` - Process payment
- `PUT /api/v1/payments/{transactionId}/refund` - Refund payment
- `GET /api/v1/payments/summary/{userId}` - Get payment summary
- `POST /api/v1/payments/search` - Search payments
- `POST /api/v1/payments/bulk` - Bulk payments
- `GET /api/v1/payments/analytics/dashboard` - Get analytics

### Account Endpoints
- `POST /api/v1/accounts/amount` - Add amount
- `POST /api/v1/accounts/transfer` - Transfer funds
- `GET /api/v1/accounts/{accountNumber}/balance` - Check balance

### User Endpoints
- `POST /api/v1/users` - Create user
- `GET /api/v1/users/{userId}` - Get user
- `GET /api/v1/users/all` - Get all users

## Features Highlights

### Responsive Design
- Desktop-first approach
- Tablet support (768px breakpoints)
- Mobile-optimized views

### Professional UI
- Modern gradient color scheme (#667eea to #764ba2)
- Clean typography
- Consistent spacing (Material Design)
- Smooth transitions and animations

### User Experience
- Loading states with spinners
- Error handling with snackbar notifications
- Form validation
- Confirmation dialogs for critical actions
- Pagination for large datasets

### Security
- Session-based authentication
- Secure token handling
- HTTPS ready
- Rate limiting support

## Configuration

### Environment Variables
Create an `environment.ts` file:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api/v1'
};
```

### Theming
Material theme is configured in `src/styles.scss`. To customize the color scheme, modify the theme palette:
```scss
$payment_ui-theme: mat.define-theme((
  color: (
    theme-type: light,
    primary: mat.$custom-palette,
    tertiary: mat.$custom-palette,
  ),
));
```

## Performance Optimization

- ✅ Lazy loading for route modules
- ✅ Tree-shaking ready
- ✅ Ahead-of-time (AOT) compilation
- ✅ Bundle size optimization
- ✅ OnPush change detection strategy

## Browser Support

- ✅ Chrome (latest)
- ✅ Firefox (latest)
- ✅ Safari (latest)
- ✅ Edge (latest)

## Troubleshooting

### CORS Issues
If you encounter CORS errors, ensure the backend API is configured with proper CORS headers:
```
Access-Control-Allow-Origin: http://localhost:4200
Access-Control-Allow-Methods: GET, POST, PUT, DELETE
Access-Control-Allow-Headers: Content-Type, Authorization
```

### Port Already in Use
If port 4200 is in use, specify a different port:
```bash
ng serve --port 4201
```

## Contributing

1. Follow Angular style guide
2. Use reactive forms for new forms
3. Add proper error handling
4. Write descriptive commit messages
5. Test all new features

## Documentation

- [Angular Documentation](https://angular.dev)
- [Angular Material](https://material.angular.io)
- [TypeScript Documentation](https://www.typescriptlang.org)

## Support

For issues or questions, contact the development team or create an issue in the project repository.

## License

This project is proprietary software. All rights reserved.

---

**Last Updated**: June 14, 2026
**Angular Version**: 18.x
**Material Version**: 18.x

