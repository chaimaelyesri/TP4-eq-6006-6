import { describe, it, expect, vi, beforeEach } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import axios from 'axios'
import EmergencyShuttlesView from '../EmergencyShuttlesView.vue'

vi.mock('axios')

const MANIFEST_URL = '/cruises/JUPITER_MOONS_EXPLORATION_2085/emergencyShuttles'

const ANY_MANIFEST = {
  cost: 200000,
  emergencyShuttles: [
    {
      type: 'RESCUE_SHIP',
      travelers: [{ travelerId: 'T1', travelerName: 'John Doe' }],
      crewMembers: [{ employeeId: 'ABC123', crewMemberName: 'Jane Doe' }],
    },
    {
      type: 'STANDARD_SHUTTLE',
      travelers: [{ travelerId: 'T2', travelerName: 'Jack Doe' }],
      crewMembers: [],
    },
  ],
}

const EMPTY_MANIFEST = { cost: 0, emergencyShuttles: [] }

const mockGetManifest = (manifest: unknown) => {
  vi.mocked(axios.get).mockResolvedValue({ data: manifest })
}

const fetchManifest = async (wrapper: ReturnType<typeof mount>) => {
  await wrapper.find('[data-cy="fetch-emergency-shuttles-manifest"]').trigger('click')
  await flushPromises()
}

describe('EmergencyShuttlesView', () => {
  beforeEach(() => {
    vi.resetAllMocks()
    vi.spyOn(console, 'log').mockImplementation(() => {})
    vi.spyOn(console, 'error').mockImplementation(() => {})
  })

  it('does not display the manifest details before the manifest is fetched', () => {
    const wrapper = mount(EmergencyShuttlesView)

    expect(wrapper.find('#manifest-details').exists()).toBe(false)
  })

  it('requests the emergency shuttles manifest of the cruise', async () => {
    mockGetManifest(EMPTY_MANIFEST)
    const wrapper = mount(EmergencyShuttlesView)

    await fetchManifest(wrapper)

    expect(axios.get).toHaveBeenCalledWith(MANIFEST_URL)
  })

  it('displays the shuttles with their travelers, crew members and the total cost', async () => {
    mockGetManifest(ANY_MANIFEST)
    const wrapper = mount(EmergencyShuttlesView)

    await fetchManifest(wrapper)

    expect(wrapper.find('[data-cy="total-cost"]').text()).toBe('200000')
    const shuttles = wrapper.findAll('[data-cy="emergency-shuttle"]')
    expect(shuttles).toHaveLength(ANY_MANIFEST.emergencyShuttles.length)
    expect(shuttles[0].text()).toContain('RESCUE_SHIP')
    expect(shuttles[0].text()).toContain('T1')
    expect(shuttles[0].text()).toContain('John Doe')
    expect(shuttles[0].text()).toContain('ABC123')
    expect(shuttles[0].text()).toContain('Jane Doe')
    expect(shuttles[1].text()).toContain('STANDARD_SHUTTLE')
    expect(shuttles[1].text()).toContain('Jack Doe')
  })

  it('makes the button red when the obtained manifest is empty', async () => {
    mockGetManifest(EMPTY_MANIFEST)
    const wrapper = mount(EmergencyShuttlesView)

    await fetchManifest(wrapper)

    expect(wrapper.find('#fetch-manifest-button').classes()).toContain('red-button')
  })

  it('does not make the button red when the obtained manifest is not empty', async () => {
    mockGetManifest(ANY_MANIFEST)
    const wrapper = mount(EmergencyShuttlesView)

    await fetchManifest(wrapper)

    expect(wrapper.find('#fetch-manifest-button').classes()).not.toContain('red-button')
  })
})
