from pathlib import Path
import xml.etree.ElementTree as ET
def read(name):
    return next(Path('.').rglob(name)).read_text()
assert [l for l in Path('gradle.properties').read_text().splitlines() if l.startswith('isFullBuild=')] == ['isFullBuild=false']
app = Path('androidApp/src/main')
a = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(app/'AndroidManifest.xml').find('application')
assert manifest.get(a+'allowBackup') == 'false'
for node in [manifest,*manifest.findall('activity-alias')]:
    assert node.get(a+'icon') == '@drawable/bunyu_audio'
assert ET.parse(app/'res/xml/network_security_config.xml').find('base-config').get('cleartextTrafficPermitted') == 'false'
for p in [app/'res/drawable/bunyu_audio.xml',*Path('androidApp/src').glob('*/res/values/app_name.xml')]:
    ET.parse(p)
prefs = read('DataStoreManagerImpl.kt')
for key in 'SEND_BACK_TO_GOOGLE SPONSOR_BLOCK_ENABLED LASTFM_SCROBBLE_ENABLED LIBREFM_SCROBBLE_ENABLED TEAL_SCROBBLE_ENABLED LISTENBRAINZ_SCROBBLE_ENABLED'.split():
    assert f'preferences[{key}] ?: FALSE' in prefs,key
for field in ('autoCheckForUpdates', 'blogNotificationEnabled', 'helpBuildLyricsDatabase'):
    assert prefs.split('override val ' + field, 1)[1].split('=', 1)[1].strip().startswith('kotlinx.coroutines.flow.flowOf(FALSE)')
assert 'ShareSavedLyricsDialog(' not in read('HomeScreen.kt')
assert '.getTidalRemoteConfig(' not in read('CommonRepositoryImpl.kt')
assert '.getSimpMusicChart(' not in read('PlaylistRepositoryImpl.kt')
assert 'signingCerts.singleOrNull() == expected' in read('SharedViewModel.kt')
print('Bunyu Audio source checks passed')
