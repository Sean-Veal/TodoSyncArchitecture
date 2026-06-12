//
//  TodoWidget.swift
//  TodoWidget
//
//  Created by Sean Veal on 6/12/26.
//

import WidgetKit
import SwiftUI
import AppIntents

struct Provider: TimelineProvider {
    func placeholder(in context: Context) -> SimpleEntry {
        SimpleEntry(date: Date(), todos: [.init(id: 1, name: "Todo", isCompleted: false)])
    }

    func getSnapshot(in context: Context, completion: @escaping (SimpleEntry) -> ()) {
        let entry = SimpleEntry(date: Date(), todos: [.init(id: 1, name: "Todo", isCompleted: false)])
        completion(entry)
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<Entry>) -> ()) {

        // Generate a timeline consisting of five entries an hour apart, starting from the current date.
        Task {
            var entries: [SimpleEntry] = []
            do {
                let path = SharedUserDefaults.get(key: "dbUrl") as? String
                let datasource = try TodoLocalDatasource(path: path)
                let vm = TodoWidgetViewModel(localDatasource: datasource, context: context)
                let todos = await vm.getDataEntry()
                entries = [.init(date: .now, todos: todos)]
            } catch {
                print("Unable to create widget vm: \(error)")
            }
            
            let timeline = Timeline(entries: entries, policy: .atEnd)
            completion(timeline)
        }
    }
}

struct SimpleEntry: TimelineEntry {
    let date: Date
    let todos: [TodoModel]
}

struct TodoWidgetEntryView : View {
    var entry: Provider.Entry

    var body: some View {
        if entry.todos.isEmpty {
            Text("Nothing to show")
        } else {
            ForEach(entry.todos) { todo in
                let isFirst = entry.todos.first == todo
                if !isFirst {
                    Divider()
                }
                TodoWidgetView(todo: todo)
            }
        }
    }
}

struct TodoWidgetView: View {
    @State private var isChecked: Bool = false
    private let todo: TodoModel
    
    init(todo: TodoModel) {
        self.isChecked = todo.isCompleted
        self.todo = todo
    }
    
    var body: some View {
        HStack {
            Text("\(todo.id)")
            Text(todo.name)
            Spacer(minLength: 0)
            Button(intent: TodoIntent(id: todo.id, isCompleted: !todo.isCompleted)) {
                Text("Mark Completed")
                    .foregroundStyle(.white)
                    .padding()
                    .background(
                        Capsule().fill(.blue)
                    )
            }
        }
    }
}

struct TodoIntent: AppIntent {
    
    
    static let title: LocalizedStringResource = "Mark Completed"
    
    @Parameter(title: "Id")
    var id: Int
    
    @Parameter(title: "isCompleted")
    var isCompleted: Bool
    
    init() {
        
    }
    
    init(id: Int, isCompleted: Bool) {
        self.id = id
        self.isCompleted = isCompleted
    }
    
    func perform() async throws -> some IntentResult {
        let path = SharedUserDefaults.get(key: "dbUrl") as? String
        let datasource = try TodoLocalDatasource(path: path)
        guard var todo = try await datasource.read().first(where: { $0.id == id }) else {
            throw NSError(domain: "Widget", code: -1)
        }
        todo.isCompleted = isCompleted
        try await datasource.update(todo: todo)
        WidgetCenter.shared.reloadAllTimelines()
        return .result()
    }
}

struct TodoWidget: Widget {
    let kind: String = "TodoWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: Provider()) { entry in
            if #available(iOS 17.0, *) {
                TodoWidgetEntryView(entry: entry)
                    .containerBackground(.fill.tertiary, for: .widget)
            } else {
                TodoWidgetEntryView(entry: entry)
                    .padding()
                    .background()
            }
        }
        .configurationDisplayName("My Widget")
        .description("This is an example widget.")
    }
}
