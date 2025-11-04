//
//  RNUnity.m
//  RNUnity
//
//  Objective-C bridge file for Swift module
//

#import <React/RCTBridgeModule.h>
#import <React/RCTEventEmitter.h>

@interface RCT_EXTERN_MODULE(RNUnity, RCTEventEmitter)

RCT_EXTERN_METHOD(initialize)
RCT_EXTERN_METHOD(invokeHandshake)
RCT_EXTERN_METHOD(invokeCommand:(NSString *)message)

@end
