//
//  TodoWidgetViewModel.swift
//  TodoWidgetExtension
//
//  Created by Sean Veal on 6/12/26.
//

import Foundation
import WidgetKit

final class TodoWidgetViewModel {
    private let localDatasource: LocalDatasource
    private let context: TimelineProviderContext
    
    init(localDatasource: LocalDatasource, context: TimelineProviderContext) {
        self.localDatasource = localDatasource
        self.context = context
    }
    
    func getDataEntry() async -> [TodoModel] {
        var todos: [TodoModel] = []
        let prefix = switch context.family {
        case .systemMedium:
            2
        case .systemLarge:
            5
        case .systemExtraLarge:
            7
        default: 1
        }
        do {
            let data = try await localDatasource.read().filter { !$0.isCompleted }
            todos = Array(data.prefix(prefix))
        } catch {
            print("Unable to get todo data: \(error)")
        }
        return todos
    }
    
    
    
}
