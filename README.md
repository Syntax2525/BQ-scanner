# BQScanner QR Scanner Android App

A modern Android application for scanning QR codes to access BQScanner events and webapp content.

## Features

- **QR Code Scanning**: Real-time QR code detection using CameraX and ML Kit
- **BQScanner Integration**: Automatically detects and opens BQScanner-specific QR codes
- **Modern UI**: Beautiful Material Design interface with BQScanner branding
- **Camera Controls**: Flash toggle and intuitive scanning interface
- **Result Management**: Copy to clipboard and open URLs functionality
- **Permission Handling**: Graceful camera permission requests

## Screenshots

The app features:
- Clean main screen with BQScanner branding
- Full-screen camera preview with scanning frame
- Real-time QR code detection
- Result dialog with copy/open options

## Technical Details

### Dependencies
- **CameraX**: For camera preview and image capture
- **ML Kit Barcode Scanning**: For QR code detection
- **Material Design Components**: For modern UI
- **PermissionX**: For runtime permission handling

### Architecture
- **MainActivity**: Home screen with scan button and history
- **QRScannerActivity**: Full-screen camera interface for scanning
- **QRResultDialog**: Dialog for displaying and acting on scan results

### Key Features
1. **Camera Integration**: Uses CameraX for optimal camera performance
2. **QR Detection**: ML Kit provides fast and accurate QR code recognition
3. **BQScanner Detection**: Automatically identifies BQScanner-specific QR codes
4. **URL Handling**: Opens valid URLs in the default browser
5. **Clipboard Integration**: Easy copying of scanned content

## Setup Instructions

1. **Clone the repository**
2. **Open in Android Studio**
3. **Sync project with Gradle files**
4. **Build and run on device or emulator**

## Permissions

The app requires the following permissions:
- `CAMERA`: For QR code scanning functionality

## Usage

1. **Launch the app** - You'll see the BQScanner QR Scanner home screen
2. **Tap "Scan QR Code"** - Grant camera permission if prompted
3. **Point camera at QR code** - Position the QR code within the scanning frame
4. **View results** - The app will automatically detect and process the QR code
5. **Take action** - Copy content or open URLs as needed

## BQScanner Integration

The app is specifically designed to work with BQScanner QR codes. It automatically detects:
- URLs containing "BQScanner" or "event-nest"
- URLs starting with "https://BQScanner"
- Custom BQScanner protocol URLs (BQScanner://)

When an BQScanner QR code is detected, the app will automatically open it in the default browser.

## Development

### Project Structure
```
app/
├── src/main/
│   ├── java/com/example/BQScanner/
│   │   ├── MainActivity.java          # Main screen
│   │   ├── QRScannerActivity.java     # Camera scanning
│   │   └── QRResultDialog.java        # Result dialog
│   ├── res/
│   │   ├── layout/                    # UI layouts
│   │   ├── drawable/                  # Icons and graphics
│   │   ├── values/                    # Colors, strings, themes
│   │   └── ...
│   └── AndroidManifest.xml           # App configuration
```

### Customization

To customize the app for your BQScanner instance:
1. Update the `isBQScannerQRCode()` method in `MainActivity.java`
2. Modify the color scheme in `res/values/colors.xml`
3. Update app name and branding in `res/values/strings.xml`

## Requirements

- Android API 24+ (Android 7.0)
- Camera hardware
- Internet connection (for opening URLs)

## License

This project is part of the BQScanner ecosystem.

