
# Caravyn - Ty Dickson (tbf8je)

## Website
Website https://caravyn.com/blog/android-development

## APK
https://github.com/tydickson5/MobileApplicationDevelopmentProjects/releases/tag/v1.0.0/app-release.apk

## Notes
Went for 100 xp. I was permitted to use Supabase for this project because of my previously existing API.

## AI Usage
I tried to use AI sparingly and only for bugs that I could not fix. I used it to help me create the navigation bar, show the camera in app, learn some features like LaunchEffect and viewModelScope.launch to help with coroutine launch in the view models, and in some of the Supabase auth implementations with auth checks and JWS token uploading to bodies of outgoing requests.

## Features
1. Main map screen with MapBox map with GPS use for posting to it (Meaningful GPS use 25xp). Pulls from my custom Caravyn API (https://github.com/tydickson5/caravynbackend) 20xp
2. Posting with image taken from camera. Ability to add a caption. GPS grabs users location when making post (GPS, Camera use in app 25xp, external API, file storage in Supabase 20xp)
3. Account screen with users posts from API as well as some user settings
  a. Change username
  b. Set screen to open to - Map or Create post
  c. Change light/dark/system mode
4. Login/signup with email/password or Google 10xp

## Supabase security rules 
<img width="1138" height="345" alt="Screenshot 2026-12-08 at 6 07 05 PM" src="https://github.com/user-attachments/assets/f863cf19-f2d0-47a5-a667-53d300aa1716" />
<img width="1140" height="401" alt="Screenshot 2026-12-08 at 6 07 53 PM" src="https://github.com/user-attachments/assets/c478e8fb-64e7-472d-8887-924a644262f6" />
