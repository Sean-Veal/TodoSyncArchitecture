//
//  LocalDatasource.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation
import GRDB
import WidgetKit


protocol LocalDatasource: TodoDatasource {
    func dropTable() async throws
    func readSyncTable() async throws -> [SyncTable]
    func deleteSyncEntry(syncData: SyncTable) async throws
}

final class TodoLocalDatasource: LocalDatasource {
    
    
    private let dbPool: DatabasePool
    
    init(path: String? = nil) throws {
        self.dbPool = try Self.setup(path: path)
    }
    
    private static func setup(path: String?) throws -> DatabasePool {
        
        guard let appSupport = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: "group.com.seanveal.Todo") else { throw LocalError.noDbConnection }
        let directoryUrl = appSupport.appendingPathComponent("MyDatabase", isDirectory: true)
        try FileManager.default.createDirectory(at: directoryUrl, withIntermediateDirectories: true)
        let dbUrl = directoryUrl.appendingPathComponent("todo.sqlite")
        var pool: DatabasePool
        if let path {
            pool = try DatabasePool(path: path)
        } else {
            SharedUserDefaults.set(value: dbUrl.path, key: "dbUrl")
            pool = try DatabasePool(path: dbUrl.path)
        }
        
        try pool.write { db in
            do {
                try db.create(table: "todoModel") { table in
                    table.primaryKey("id", .integer)
                    table.column("name", .text)
                    table.column("isCompleted", .boolean)
                }
            } catch {
                print("Failed to create todoModel Table: \(error)")
            }
            
            do {
                try db.create(table: "syncTable") { table in
                    table.primaryKey("id", .integer)
                    table.column("name", .text)
                    table.column("isCompleted", .boolean)
                    table.column("tableStatus", .text)
                }
            } catch {
                print("Failed to create syncTable Table: \(error)")
            }
        }
        return pool
    }
    
    func read() async throws -> [TodoModel] {
        return try await dbPool.read { db in
            let models = try TodoModel
                .orderByPrimaryKey()
                .fetchAll(db)
            print("Todo count: \(try? TodoModel.fetchCount(db))")
            return models
        }
    }
    
    func readSyncTable() async throws -> [SyncTable] {
        return try await dbPool.read { db in
            try SyncTable
                .orderByPrimaryKey()
                .fetchAll(db)
        }
    }
    
    func create(todo: TodoModel) async throws {
        let syncObject = SyncTable(todo: todo, status: .created)
        try await dbPool.write { db in
            try todo.insert(db)
            try syncObject.insert(db)
        }
        WidgetCenter.shared.reloadAllTimelines()
    }
    
    func update(todo: TodoModel) async throws {
        let syncObject = SyncTable(todo: todo, status: .updated)
        try await dbPool.write { db in
            try todo.update(db)
            try syncObject.save(db)
        }
        WidgetCenter.shared.reloadAllTimelines()
    }
    
    func delete(todo: TodoModel) async throws {
        let syncObject = SyncTable(todo: todo, status: .deleted)
        try await dbPool.write { db in
            try todo.delete(db)
            try syncObject.update(db)
        }
        WidgetCenter.shared.reloadAllTimelines()
    }
    
    func deleteSyncEntry(syncData: SyncTable) async throws {
        try await dbPool.write { db in
            try syncData.delete(db)
        }
    }
    
    func dropTable() async throws {
        try await dbPool.erase()
    }
    
    deinit {
        do {
            try dbPool.close()
        } catch {
            print("unable to close db")
        }
    }
    
}
