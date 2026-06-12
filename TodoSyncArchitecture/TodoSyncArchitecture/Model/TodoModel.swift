//
//  TodoModel.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation
import GRDB

struct TodoModel: Identifiable, Hashable, Codable, FetchableRecord, PersistableRecord {
    var id: Int
    var name: String
    var isCompleted: Bool
    
    enum Columns {
        static let name = Column(CodingKeys.name)
        static let isCompleted = Column(CodingKeys.isCompleted)
    }
}

struct SyncTable: Identifiable, Hashable, Codable, FetchableRecord, PersistableRecord {
    var id: Int
    var name: String
    var isCompleted: Bool
    var tableStatus: TableStatus
    
    enum Columns {
        static let name = Column(CodingKeys.name)
        static let isCompleted = Column(CodingKeys.isCompleted)
        static let tableStatus = Column(CodingKeys.tableStatus)
    }
    
    enum TableStatus: String, Codable {
        case created
        case updated
        case deleted
    }
    
    init(id: Int, name: String, isCompleted: Bool, tableStatus: TableStatus) {
        self.id = id
        self.name = name
        self.isCompleted = isCompleted
        self.tableStatus = tableStatus
    }
    
    init(todo: TodoModel, status: TableStatus) {
        self.id = todo.id
        self.name = todo.name
        self.isCompleted = todo.isCompleted
        self.tableStatus = status
    }
    
    func toTodo() -> TodoModel {
        return .init(id: id, name: name, isCompleted: isCompleted)
    }
}
