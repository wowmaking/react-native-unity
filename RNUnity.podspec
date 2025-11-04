require 'json'

package = JSON.parse(File.read(File.join(__dir__, 'package.json')))

Pod::Spec.new do |s|
  s.name         = "RNUnity"
  s.version      = package['version']
  s.summary      = package['description']
  s.license      = package['license']
  s.homepage     = package['repository']['url']
  s.authors      = package['author']
  s.platform     = :ios, "15.4"
  s.source       = { :git => s.homepage, :tag => "v#{s.version}" }
  s.source_files  = "ios/RNUnity/**/*.{h,m,swift}"
  s.requires_arc = true
  s.swift_version = '5.0'

  s.xcconfig = {
    'FRAMEWORK_SEARCH_PATHS' => '$(inherited) $(BUILD_ROOT)/** $(CONFIGURATION_BUILD_DIR)/../**',
    'SWIFT_OBJC_BRIDGING_HEADER' => '$(PODS_TARGET_SRCROOT)/ios/RNUnity/RNUnity-Bridging-Header.h'
  }

  s.dependency "React-Core"

end
