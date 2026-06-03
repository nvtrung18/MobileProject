# Refactor UI: Login & Register Screens

## Goal Description

Update the user interface of the `LoginScreen.kt` and `RegisterScreen.kt` to align with the Master Design Tokens and layout specifications defined in `loginreg-change-plan.md`. The changes focus solely on UI components while preserving existing view models, state management, and network interactions.

## User Review Required

> [!IMPORTANT]
> - All backend logic calls (`viewModel.login`, `viewModel.register`), view states, and variable bindings (e.g., `email`, `password`) will remain unchanged.
> - A new reusable composable `EMoneyTextField` will be introduced in `SharedComponents.kt` to standardize input fields.
> - Please review the proposed UI adjustments and approve before execution.

## Open Questions

> [!WARNING]
> - Should the `EMoneyTextField` component include a parameter for custom error messages, or will validation be handled elsewhere?
> - Should the gradient header background be applied globally via a theme, or only on the Login screen?

## Proposed Changes

---
### UI Components Layer

#### [MODIFY] SharedComponents.kt
- **[NEW]** Create `EMoneyTextField` composable wrapping `OutlinedTextField`.
  - Fixed height `52.dp`.
  - Rounded corners `RoundedCornerShape(12.dp)`.
  - Border stroke `1.5.dp`.
  - Focus animation: border color transitions from Gray `#E5E7EB` to Primary `#8B7FE8`.
  - Accept leading/trailing icons and configurable `KeyboardOptions`.
  - Optional `errorMessage` parameter (default empty) for displaying validation errors.

---
### Authentication Screens

#### [MODIFY] LoginScreen.kt
- Wrap the whole screen in a vertically scrollable `Column` with horizontal padding `24.dp` to prevent keyboard overlap.
- Header:
  - Gradient box `44dp x 44dp` with rounded `12dp`, linear gradient Purple → Teal.
  - Adjacent "EMoney" text.
  - Top padding `64dp`, spacing to welcome title `40dp`.
- Typography: welcome title `32.sp`, Bold, letter spacing `-0.5.sp`.
- Replace existing input fields with the new `EMoneyTextField`.
- Update Login button style: primary background, drop shadow (Y‑offset 4px, opacity 0.35), rounded corners.

#### [MODIFY] RegisterScreen.kt
- Preserve existing 3‑step state machine.
- Top indicator bar redesign:
  - Back button: square `40dp x 40dp`, rounded `12dp`, gray border.
  - Step circles with connecting `2dp` lines; dynamic colors:
    - Completed: Teal `#4ECDC4` + Check icon.
    - Current: Purple `#8B7FE8`.
    - Upcoming: Light gray `#F3F4F6`.
- Step 1 (Personal Info):
  - Group "Họ" and "Tên" into a `Row` using `Modifier.weight(1f)` for equal width.
  - Date of Birth field: `KeyboardType.Number`, auto‑format `dd/mm/yyyy` on text change.
- Step 2 (Contact Info):
  - Use `EMoneyTextField` for Email and Phone fields.
- Step 3 (Security):
  - Use `EMoneyTextField` for Password and Confirm Password.
  - Add Real‑time Security Checklist UI block (background `#F9F8FF`, border `#EDE9FD`).
  - Implement validation logic (≥8 chars, ≥1 uppercase, ≥1 special char, ≥1 digit) with visual circle indicators turning Teal `#4ECDC4` when satisfied.

---
## Verification Plan

### Manual Verification
- Deploy the app to an Android emulator or device.
- Confirm Login and Register screens match the specified dimensions, colors, gradients, and typography.
- Test `EMoneyTextField` focus border animation and icon rendering.
- Validate Register step indicator bar updates colors correctly on navigation.
- Verify DOB field auto‑formats input `01012000` → `01/01/2000`.
- Ensure Real‑time checklist circles light up appropriately as password criteria are met.
- Perform a full login and registration flow to ensure API calls and navigation remain functional.
