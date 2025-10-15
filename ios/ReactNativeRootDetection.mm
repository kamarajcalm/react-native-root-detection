#import "ReactNativeRootDetection.h"
#import <dlfcn.h>
#import <sys/types.h>
#import <sys/sysctl.h>
#ifndef P_TRACED
#define P_TRACED 0x00000800
#endif
#import <dlfcn.h>
@implementation ReactNativeRootDetection
RCT_EXPORT_MODULE()

    RCT_EXPORT_METHOD(isDeviceRooted:(RCTPromiseResolveBlock)resolve
                      reject:(RCTPromiseRejectBlock)reject)
    {
        BOOL isJailbroken = NO;

        // Check for Cydia app
        if ([[NSFileManager defaultManager] fileExistsAtPath:@"/Applications/Cydia.app"]) {
            isJailbroken = YES;
        }

        // Check for other suspicious apps
        NSArray *suspiciousApps = @[
            @"/Applications/blackra1n.app",
            @"/Applications/FakeCarrier.app",
            @"/Applications/Icy.app",
            @"/Applications/IntelliScreen.app",
            @"/Applications/MxTube.app",
            @"/Applications/RockApp.app",
            @"/Applications/SBSettings.app",
            @"/Applications/WinterBoard.app",
            @"/Applications/Palera1n.app",
            @"/Applications/Sileo.app",
            @"/Applications/Zebra.app",
            @"/Applications/TrollStore.app",
            @"/var/containers/Bundle/Application/TrollStore.app",
            @"/Applications/checkra1n.app",
            @"/var/jb/Applications/Cydia.app",
            @"/var/jb/Applications/Sileo.app",
            @"/var/jb/Applications/Zebra.app"
        ];
        for (NSString *path in suspiciousApps) {
            if ([[NSFileManager defaultManager] fileExistsAtPath:path]) {
                isJailbroken = YES;
                break;
            }
        }

        // Check for suspicious system paths
        NSArray *suspiciousPaths = @[
            @"/Library/MobileSubstrate/MobileSubstrate.dylib",
            @"/bin/bash",
            @"/usr/sbin/sshd",
            @"/etc/apt",
            @"/private/var/lib/apt/",
            @"/private/var/stash",
            @"/var/binpack",
            @"/var/jb"
        ];
        for (NSString *path in suspiciousPaths) {
            if ([[NSFileManager defaultManager] fileExistsAtPath:path]) {
                isJailbroken = YES;
                break;
            }
        }

        // Try to write in system directory
        NSString *testPath = @"/private/jailbreak_test.txt";
        NSError *error = nil;
        [@"test" writeToFile:testPath atomically:YES encoding:NSUTF8StringEncoding error:&error];
        if (!error) {
            isJailbroken = YES;
            // Clean up
            [[NSFileManager defaultManager] removeItemAtPath:testPath error:nil];
        }

        // Check for sandbox violation
        NSString *sandboxPath = @"/private/sandbox_test.txt";
        error = nil;
        [@"sandbox_test" writeToFile:sandboxPath atomically:YES encoding:NSUTF8StringEncoding error:&error];
        if (!error) {
            isJailbroken = YES;
            [[NSFileManager defaultManager] removeItemAtPath:sandboxPath error:nil];
        }

        // Check for suspicious dylibs
        NSArray *suspiciousDylibs = @[
            @"SubstrateLoader.dylib",
            @"libhooker.dylib",
            @"SubstrateBootstrap.dylib",
            @"libsubstitute.dylib",
            @"libellekit.dylib"
        ];
        for (NSString *dylib in suspiciousDylibs) {
            void *handle = dlopen([dylib UTF8String], RTLD_NOW);
            if (handle) {
                isJailbroken = YES;
                dlclose(handle);
                break;
            }
        }

        // Simulator check
        #if TARGET_OS_SIMULATOR
        isJailbroken = NO;
        #endif

        resolve(@(isJailbroken));
    }

    RCT_EXPORT_METHOD(isDeveloperOptionsEnabled:(RCTPromiseResolveBlock)resolve
                      reject:(RCTPromiseRejectBlock)reject)
    {
        BOOL isEnabled = NO;

        // Check if debugger is attached
        int name[4];
        name[0] = CTL_KERN;
        name[1] = KERN_PROC;
        name[2] = KERN_PROC_PID;
        name[3] = getpid();
        struct kinfo_proc info;
        size_t info_size = sizeof(info);
        info.kp_proc.p_flag = 0;
        if (sysctl(name, 4, &info, &info_size, NULL, 0) == 0) {
            isEnabled = ((info.kp_proc.p_flag & P_TRACED) != 0);
        }

        // Check for Xcode environment variable
        if (getenv("DYLD_INSERT_LIBRARIES") != NULL) {
            isEnabled = YES;
        }

        resolve(@(isEnabled));
    }

- (std::shared_ptr<facebook::react::TurboModule>)getTurboModule:
    (const facebook::react::ObjCTurboModule::InitParams &)params
{
    return std::make_shared<facebook::react::NativeReactNativeRootDetectionSpecJSI>(params);
}

@end
