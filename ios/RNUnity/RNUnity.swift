import Foundation
import UIKit
import React

// Type definitions for Unity callbacks
typealias UnityReceiveHandshake = @convention(c) () -> Void
typealias UnityReceiveCommand = @convention(c) (UnsafePointer<CChar>?) -> Void

// Unity Framework Protocols
@objc protocol RNUnityAppController: UIApplicationDelegate {
    var window: UIWindow? { get }
}

@objc protocol RNUnityFramework: NSObjectProtocol {
    static func getInstance() -> RNUnityFramework
    func appController() -> RNUnityAppController?
    func setExecuteHeader(_ header: UnsafePointer<mach_header>?)
    func setDataBundleId(_ bundleId: UnsafePointer<CChar>?)
    func runEmbedded(withArgc argc: Int32, argv: UnsafeMutablePointer<UnsafeMutablePointer<CChar>?>?, appLaunchOpts: [AnyHashable: Any]?)
}

@objc(RNUnity)
class RNUnity: RCTEventEmitter {

    // MARK: - Static Properties

    private static var _argc: Int32 = 0
    private static var _argv: UnsafeMutablePointer<UnsafeMutablePointer<CChar>?>?
    private static var _ufw: RNUnityFramework?
    private static var _sharedInstance: RNUnity?
    private static var _receiverHandshake: UnityReceiveHandshake?
    private static var _receiverCommand: UnityReceiveCommand?

    private static let lock = NSLock()

    @objc static var argc: Int32 {
        get {
            lock.lock()
            defer { lock.unlock() }
            return _argc
        }
        set {
            lock.lock()
            defer { lock.unlock() }
            _argc = newValue
        }
    }

    @objc static var argv: UnsafeMutablePointer<UnsafeMutablePointer<CChar>?>? {
        get {
            lock.lock()
            defer { lock.unlock() }
            return _argv
        }
        set {
            lock.lock()
            defer { lock.unlock() }
            _argv = newValue
        }
    }

    @objc static var ufw: RNUnityFramework? {
        get {
            lock.lock()
            defer { lock.unlock() }
            return _ufw
        }
        set {
            lock.lock()
            defer { lock.unlock() }
            _ufw = newValue
        }
    }

    // MARK: - Instance Properties

    private var hasListeners = false

    // MARK: - Public Methods

    @objc static func launch(options launchOptions: [AnyHashable: Any]?) -> RNUnityFramework? {
        if ufw == nil {
            var bundlePath = Bundle.main.bundlePath
            bundlePath = bundlePath + "/Frameworks/UnityFramework.framework"

            guard let bundle = Bundle(path: bundlePath) else {
                return nil
            }

            if !bundle.isLoaded {
                bundle.load()
            }

            guard let frameworkClass = bundle.principalClass as? RNUnityFramework.Type else {
                return nil
            }

            let framework = frameworkClass.getInstance()

            if framework.appController() == nil {
                // Unity is not initialized
                framework.setExecuteHeader(&_mh_execute_header)
            }

            if let bundleId = bundle.bundleIdentifier {
                bundleId.withCString { cString in
                    framework.setDataBundleId(cString)
                }
            }

            framework.runEmbedded(withArgc: argc, argv: argv, appLaunchOpts: launchOptions)

            ufw = framework
        }

        return ufw
    }

    @objc static func setReceiver(handshake: @escaping UnityReceiveHandshake, command: @escaping UnityReceiveCommand) {
        _receiverHandshake = handshake
        _receiverCommand = command
    }

    @objc static func sendMessage(_ message: UnsafePointer<CChar>?) {
        guard let message = message else { return }
        let messageString = String(cString: message)
        _sharedInstance?.sendMessage(messageString)
    }

    // MARK: - RCTEventEmitter Overrides

    override static func requiresMainQueueSetup() -> Bool {
        return true
    }

    override func supportedEvents() -> [String] {
        return ["UnityMessage"]
    }

    override func startObserving() {
        hasListeners = true
    }

    override func stopObserving() {
        hasListeners = false
    }

    override func constantsToExport() -> [AnyHashable: Any] {
        return [:]
    }

    override var methodQueue: DispatchQueue {
        return DispatchQueue.main
    }

    // MARK: - React Native Methods

    @objc func initialize() {
        RNUnity._sharedInstance = self
    }

    @objc func invokeHandshake() {
        if RNUnity._sharedInstance != nil {
            RNUnity._receiverHandshake?()
        }
    }

    @objc func invokeCommand(_ message: String) {
        if RNUnity._sharedInstance != nil {
            let cString = toSharpString(message)
            RNUnity._receiverCommand?(cString)
        }
    }

    // MARK: - Private Methods

    private func sendMessage(_ message: String) {
        if hasListeners {
            sendEvent(withName: "UnityMessage", body: message)
        }
    }

    private func toSharpString(_ string: String) -> UnsafePointer<CChar>? {
        guard let cString = string.cString(using: .utf8) else {
            return nil
        }

        let size = cString.count
        guard size > 0 else {
            return nil
        }

        let copyString = UnsafeMutablePointer<CChar>.allocate(capacity: size + 1)
        copyString.initialize(from: cString, count: size + 1)

        return UnsafePointer(copyString)
    }
}
