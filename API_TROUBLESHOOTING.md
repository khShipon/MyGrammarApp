# API Troubleshooting Guide

## Current Issue
The Google Apps Script API is returning **403 Forbidden** errors when accessed from both the Android app and command line tools.

## API Details
- **Base URL**: `https://script.google.com/macros/s/AKfycbw-19MIL5Y8QrC43Fh7Jv8WpjbPg9k0tEjefQuYyD794BQbOqa3J0Cw9-EZtYlTTsJv/`
- **Expected Endpoint**: `/exec`
- **Parameters**: `sheet=Topics`

## Possible Causes of 403 Error

### 1. Access Restrictions
Google Apps Script may have access controls configured that:
- Require authentication
- Restrict access to specific domains/origins
- Only allow requests from specific IP addresses

### 2. Script Deployment Issues
The script might be:
- Deployed as "Execute as: Me" instead of "Execute as: User accessing the web app"
- Set to "Who has access: Only myself" instead of "Anyone"

### 3. Parameter Format
The API might expect:
- Different parameter names
- POST instead of GET requests
- Different data format (JSON body vs query parameters)

## Solutions Implemented in the App

### 1. Graceful Degradation
- **Demo Data**: When API fails, app loads sample grammar topics
- **User-Friendly Messages**: Converts technical errors to readable messages
- **Continued Functionality**: App remains usable even without API access

### 2. Multiple Request Methods
- **Primary**: GET request with query parameters
- **Fallback**: POST request with form data
- **Enhanced Headers**: Added User-Agent, Accept, and Content-Type headers

### 3. Comprehensive Error Handling
- **HTTP Status Codes**: Specific handling for 403, 404, 500
- **Network Errors**: Handles connectivity issues
- **JSON Parsing**: Validates API response structure

## Demo Data
When API is unavailable, the app shows these sample topics:
1. Parts of Speech
2. Verb Tenses  
3. Sentence Structure
4. Punctuation
5. Subject-Verb Agreement
6. Articles (a, an, the)
7. Prepositions
8. Adjectives and Adverbs
9. Passive Voice
10. Conditional Sentences

## Testing the API

### Manual Testing
You can test the API manually using these commands:

#### GET Request:
```bash
curl "https://script.google.com/macros/s/AKfycbw-19MIL5Y8QrC43Fh7Jv8WpjbPg9k0tEjefQuYyD794BQbOqa3J0Cw9-EZtYlTTsJv/exec?sheet=Topics"
```

#### POST Request:
```bash
curl -X POST "https://script.google.com/macros/s/AKfycbw-19MIL5Y8QrC43Fh7Jv8WpjbPg9k0tEjefQuYyD794BQbOqa3J0Cw9-EZtYlTTsJv/exec" -d "sheet=Topics" -H "Content-Type: application/x-www-form-urlencoded"
```

### Expected Response Format
The API should return:
```json
{
  "error": false,
  "data": [
    {
      "TopicID": 1,
      "TopicName": "Parts of Speech"
    }
  ],
  "message": "Success"
}
```

## Next Steps

### For API Owner
1. **Check Deployment Settings**: Ensure script is deployed with public access
2. **Verify Permissions**: Make sure "Anyone" can execute the script
3. **Test Endpoint**: Verify the API works from a browser or Postman
4. **CORS Headers**: Add appropriate CORS headers if needed

### For App Development
1. **Continue with Demo Data**: App is functional with sample data
2. **Add Real API Later**: Once API issues are resolved, remove demo data fallback
3. **Consider Alternative APIs**: Could integrate with other grammar APIs if needed

## Current App Status
✅ **Fully Functional**: App works with demo data  
✅ **Error Handling**: Graceful handling of API failures  
✅ **User Experience**: Clear messaging about data source  
⚠️ **API Integration**: Waiting for server-side fixes  
