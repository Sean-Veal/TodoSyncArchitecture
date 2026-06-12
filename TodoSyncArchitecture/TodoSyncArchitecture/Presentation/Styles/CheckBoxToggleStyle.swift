//
//  CheckBoxToggleStyle.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import SwiftUI

struct CheckBoxToggleStyle: ToggleStyle {
    func makeBody(configuration: Configuration) -> some View {
        HStack {
            configuration.label
            Spacer(minLength: 0)
            Image(systemName: "checkmark")
                .fontWeight(.semibold)
                .foregroundStyle(configuration.isOn ? .white : .black)
                .padding(5)
                .background {
                    RoundedRectangle(cornerRadius: 10)
                        .fill(configuration.isOn ? .green : .gray.opacity(0.08))
                }
        }
        .contentShape(.rect)
        .onTapGesture {
            configuration.$isOn.wrappedValue.toggle()
        }
        
    }
}

extension ToggleStyle where Self == CheckBoxToggleStyle {
    static var checkBoxToggleStyle: CheckBoxToggleStyle { .init() }
}
