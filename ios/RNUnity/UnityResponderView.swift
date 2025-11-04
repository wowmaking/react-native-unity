import UIKit
import React

@objc(UnityResponderView)
class UnityResponderView: RCTView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        setupView()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        setupView()
    }

    private func setupView() {
        // View setup if needed
    }
}
