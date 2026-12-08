import 'package:flutter_test/flutter_test.dart';
import 'package:iwant_app/main.dart';

void main() {
  testWidgets('I WANT app smoke test', (WidgetTester tester) async {
    await tester.pumpWidget(const IWantApp());
    expect(find.text('I WANT'), findsOneWidget);
  });
}
