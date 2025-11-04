import React

@objc(UnityResponderViewManager)
class UnityResponderViewManager: RCTViewManager {

    override static func requiresMainQueueSetup() -> Bool {
        return true
    }

    override func view() -> UIView! {
        return UnityResponderView()
    }
}
