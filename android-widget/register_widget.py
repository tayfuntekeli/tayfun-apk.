manifest_path = 'android/app/src/main/AndroidManifest.xml'
text = open(manifest_path, 'r', encoding='utf-8').read()
receiver = '''        <receiver
            android:name=".TayfunWidget"
            android:exported="true">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
                <action android:name="com.tayfun.haber.ACTION_WIDGET_REFRESH" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/tayfun_widget_info" />
        </receiver>
    </application>'''
if '.TayfunWidget' not in text:
    text = text.replace('</application>', receiver, 1)
    open(manifest_path, 'w', encoding='utf-8').write(text)
    print('Registered TayfunWidget in AndroidManifest.xml')
else:
    print('TayfunWidget already registered')
