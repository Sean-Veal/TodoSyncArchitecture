//
//  TodoPatchRequest.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation

struct TodoPatchRequest: Encodable {
    let id: Int
    let isCompleted: Bool
}
