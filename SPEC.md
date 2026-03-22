# SPEC.md - Sistema POS Cafetería La Semilla

## 1. Project Overview

**Project Name:** CafeteriaPOS
**Type:** Desktop Application (JavaFX, JAR executable)
**Core Functionality:** Point of Sale system with inventory management, product catalog, user management, and business intelligence reports for "Cafetería La Semilla".
**Target Users:** Cashiers (basic POS access) and Administrators (full system access)

## 2. Technology Stack

- **Language:** Java 17+
- **UI Framework:** JavaFX
- **Data Persistence:** JSON files (Gson library)
- **Build Tool:** Maven
- **Output:** Executable JAR

## 3. Module Structure

### 3.1 Módulo de Punto de Venta (POS)
- Login screen with username/password
- Product grid organized by categories (Bebidas Calientes, Bebidas Frías, Panadería, Botanas)
- Current order panel with quantity controls
- Payment panel: cash, card, or split payment
- Change calculator for cash payments
- Transaction confirmation dialog
- Digital receipt generation (text file download)

### 3.2 Gestión de Inventario y Almacén
- Insumos (ingredients) list with stock levels
- Minimum stock threshold configuration per ingredient
- Stock alerts when below minimum
- Kardex (inventory movement log): entries, exits, dates
- Manual stock adjustments (admin only)
- Automatic inventory deduction based on product recipes

### 3.3 Gestión de Productos y Menú
- Product catalog with name, price, category, image (optional)
- Recipe definition: which ingredients and quantities per product
- Quick code assignment for fast POS access
- Active/inactive product toggle

### 3.4 Gestión de Usuarios y Roles
- User management (CRUD): username, password, role (Cajero, Administrador)
- Role-based permissions:
  - **Cajero:** POS access, apply existing discounts, open/close shift, view own sales
  - **Administrador:** Full access to all modules
- Audit log of all system changes

### 3.5 Generación de Reportes e Inteligencia de Negocio
- Cash register closing report by shift (total sales, by payment method)
- Top 10 best-selling products (configurable time period)
- Export reports to CSV
- Daily/Monthly sales summary

## 4. Data Models (JSON)

### users.json
```json
{
  "users": [
    {"id": "uuid", "username": "string", "password": "hashed", "role": "ADMIN|CASHIER", "active": boolean}
  ]
}
```

### products.json
```json
{
  "products": [
    {"id": "uuid", "name": "string", "price": decimal, "category": "string", "quickCode": "string", "active": boolean, "recipe": [{"insumoId": "uuid", "quantity": decimal}]}
  ]
}
```

### insumos.json
```json
{
  "insumos": [
    {"id": "uuid", "name": "string", "unit": "string", "currentStock": decimal, "minStock": decimal, "cost": decimal}
  ]
}
```

### sales.json
```json
{
  "sales": [
    {"id": "uuid", "date": "ISO", "cashierId": "uuid", "items": [{"productId": "uuid", "quantity": int, "unitPrice": decimal, "discount": decimal}], "subtotal": decimal, "iva": decimal, "total": decimal, "paymentMethods": [{"type": "CASH|CARD", "amount": decimal}], "cashReceived": decimal, "change": decimal}
  ]
}
```

### kardex.json
```json
{
  "movements": [
    {"id": "uuid", "insumoId": "uuid", "type": "ENTRY|EXIT|ADJUSTMENT", "quantity": decimal, "date": "ISO", "reason": "string", "userId": "uuid"}
  ]
}
```

### shifts.json
```json
{
  "shifts": [
    {"id": "uuid", "userId": "uuid", "openTime": "ISO", "closeTime": "ISO", "openingCash": decimal, "closingCash": decimal, "totalSales": decimal, "status": "OPEN|CLOSED"}
  ]
}
```

### discounts.json
```json
{
  "discounts": [
    {"id": "uuid", "name": "string", "percentage": decimal, "active": boolean, "createdBy": "uuid"}
  ]
}
```

### audit.json
```json
{
  "entries": [
    {"id": "uuid", "userId": "uuid", "action": "string", "module": "string", "details": "string", "timestamp": "ISO"}
  ]
}
```

### config.json
```json
{
  "businessName": "Cafetería La Semilla",
  "rfc": "string",
  "ivaRate": 0.16,
  "lowStockAlertEmail": "email@example.com"
}
```

## 5. UI/UX Design Direction

### Visual Style
- Modern, clean Material Design inspired
- Card-based layouts
- Touch-friendly (large buttons for POS)

### Color Scheme
- Primary: Coffee Brown (#6F4E37)
- Secondary: Cream (#FFFDD0)
- Accent: Warm Orange (#E67E22)
- Background: Light Gray (#F5F5F5)
- Text: Dark Gray (#333333)

### Layout Approach
- **Login:** Centered card
- **Main Window:** Sidebar navigation (icons + labels) + content area
- **POS Screen:** 70% product grid, 30% order panel
- **Tables:** Clean data tables with hover effects

### Navigation Menu
1. Punto de Venta (POS)
2. Inventario
3. Productos
4. Usuarios
5. Reportes
6. Configuración
7. Cerrar Sesión

## 6. Business Rules

- All product prices include IVA (16%)
- No negative inventory allowed
- Only Administrators can create discounts
- Cashiers can only apply existing discounts
- Only active users can open/close shifts
- Ticket shows subtotal, IVA breakdown, and total
- Split payments supported (cash + card)

## 7. Acceptance Criteria

- [ ] User can login with valid credentials
- [ ] POS displays products by category
- [ ] Products can be added/removed from order
- [ ] Order total calculates correctly with IVA
- [ ] Cash payment calculates change
- [ ] Split payments work correctly
- [ ] Sale deducts ingredients based on recipe
- [ ] Low stock alerts appear when below threshold
- [ ] Inventory movements logged in Kardex
- [ ] Cash register closing shows totals by payment method
- [ ] Top 10 products report generates correctly
- [ ] Reports export to CSV
- [ ] Audit log records all changes
- [ ] Only admins can manage discounts/users
